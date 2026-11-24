const listingGrid = document.querySelector("#listing-grid");
const searchInput = document.querySelector("#search-input");
const stateFilter = document.querySelector("#state-filter");
const searchButton = document.querySelector("#search-button");
const resultsCount = document.querySelector("#results-count");
const loadError = document.querySelector("#load-error");
const listingForm = document.querySelector("#listing-form");
const formMessage = document.querySelector("#form-message");
const artIndex = document.querySelector("#art-index");
const categoryButtons = [...document.querySelectorAll(".filter-chip")];

const categoryStyles = {
    Retalhos: "art-retalhos",
    Chapas: "art-chapas",
    Tubos: "art-tubos",
    Perfis: "art-perfis",
    Rebarbas: "art-rebarbas",
    Outros: "art-outros"
};
const categoryLetters = {
    Retalhos: "R",
    Chapas: "C",
    Tubos: "T",
    Perfis: "P",
    Rebarbas: "R",
    Outros: "M"
};
let selectedCategory = "";
let activeRequestController = null;

const priceFormatter = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, (character) => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#39;"
    })[character]);
}

function createCard(anuncio) {
    const category = escapeHtml(anuncio.categoria);
    const style = categoryStyles[anuncio.categoria] ?? "art-retalhos";
    const letter = categoryLetters[anuncio.categoria] ?? "M";
    const phone = String(anuncio.whatsapp ?? "").replace(/\D/g, "");
    const message = encodeURIComponent(`Olá! Tenho interesse no anúncio: ${anuncio.titulo}`);
    const whatsappUrl = `https://wa.me/${phone}?text=${message}`;
    const location = `${anuncio.cidade} - ${anuncio.estado}`;

    return `
        <article class="listing-card">
            <div class="card-art ${style}" aria-hidden="true">
                <span>${letter}</span>
                <span class="card-category">${category}</span>
            </div>
            <div class="card-body">
                <div class="card-title-row">
                    <h3 class="card-title">${escapeHtml(anuncio.titulo)}</h3>
                    <div class="card-price">${priceFormatter.format(anuncio.preco)}<small>por ${escapeHtml(anuncio.unidade)}</small></div>
                </div>
                <p class="card-description">${escapeHtml(anuncio.descricao)}</p>
                <div class="card-meta">
                    <span class="card-location"><span aria-hidden="true">⌖</span>${escapeHtml(location)}</span>
                    <span class="card-quantity">${escapeHtml(anuncio.quantidade)} ${escapeHtml(anuncio.unidade)}</span>
                </div>
                <div class="card-footer">
                    <span class="seller-name">${escapeHtml(anuncio.vendedor)}</span>
                    <a class="whatsapp-link" href="${whatsappUrl}" target="_blank" rel="noopener noreferrer" aria-label="Conversar com ${escapeHtml(anuncio.vendedor)} pelo WhatsApp">↗ WhatsApp</a>
                </div>
            </div>
        </article>`;
}

async function loadListings() {
    if (activeRequestController) {
        activeRequestController.abort();
    }
    const controller = new AbortController();
    activeRequestController = controller;

    loadError.hidden = true;
    listingGrid.innerHTML = '<div class="loading-state">Carregando materiais<span>.</span><span>.</span><span>.</span></div>';

    const params = new URLSearchParams();
    const searchTerm = searchInput.value.trim();
    const selectedState = stateFilter ? stateFilter.value.trim() : "";
    if (searchTerm) params.set("busca", searchTerm);
    if (selectedCategory) params.set("categoria", selectedCategory);
    if (selectedState) params.set("estado", selectedState);

    try {
        const response = await fetch(`/api/anuncios?${params.toString()}`, { signal: controller.signal });
        if (!response.ok) throw new Error("Não foi possível carregar os anúncios.");
        const anuncios = await response.json();
        resultsCount.textContent = `${anuncios.length} ${anuncios.length === 1 ? "anúncio" : "anúncios"}`;
        if (artIndex && !searchTerm && !selectedCategory && !selectedState) {
            const total = String(anuncios.length).padStart(2, "0");
            artIndex.textContent = anuncios.length > 0 ? `01 — ${total}` : "00 — 00";
        }
        listingGrid.innerHTML = anuncios.length
            ? anuncios.map(createCard).join("")
            : '<div class="empty-state"><strong>Nenhum material por aqui ainda.</strong>Tente outra busca, categoria ou estado.</div>';
    } catch (error) {
        if (error.name === "AbortError") return;
        listingGrid.innerHTML = "";
        loadError.textContent = `${error.message} Confira se o servidor está rodando e tente novamente.`;
        loadError.hidden = false;
        resultsCount.textContent = "";
    } finally {
        if (activeRequestController === controller) {
            activeRequestController = null;
        }
    }
}

searchButton.addEventListener("click", loadListings);
searchInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter") loadListings();
});
if (stateFilter) {
    stateFilter.addEventListener("change", loadListings);
}
categoryButtons.forEach((button) => {
    button.addEventListener("click", () => {
        selectedCategory = button.dataset.category;
        categoryButtons.forEach((item) => item.classList.toggle("selected", item === button));
        loadListings();
    });
});

document.addEventListener("keydown", (event) => {
    if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === "k") {
        event.preventDefault();
        searchInput.focus();
    }
});

listingForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    const submitButton = listingForm.querySelector('button[type="submit"]');
    const formData = new FormData(listingForm);
    const anuncio = Object.fromEntries(formData.entries());
    anuncio.preco = Number(anuncio.preco);
    anuncio.quantidade = Number(anuncio.quantidade);
    anuncio.estado = anuncio.estado.trim().toUpperCase();
    anuncio.whatsapp = anuncio.whatsapp.trim();

    submitButton.disabled = true;
    formMessage.textContent = "Publicando seu anúncio...";
    formMessage.dataset.state = "loading";

    try {
        const response = await fetch("/api/anuncios", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(anuncio)
        });
        if (!response.ok) {
            const details = await response.json().catch(() => null);
            const firstFieldError = details?.errors ? Object.values(details.errors)[0] : null;
            const reason = firstFieldError || details?.message || "Revise os campos e tente novamente.";
            throw new Error(typeof reason === "string" ? reason : "Revise os campos e tente novamente.");
        }
        listingForm.reset();
        formMessage.textContent = "Anúncio publicado! Ele já está no mural.";
        formMessage.dataset.state = "success";
        selectedCategory = "";
        categoryButtons.forEach((item) => item.classList.toggle("selected", !item.dataset.category));
        searchInput.value = "";
        if (stateFilter) stateFilter.value = "";
        await loadListings();
        document.querySelector("#anuncios").scrollIntoView({ behavior: "smooth" });
    } catch (error) {
        formMessage.textContent = `Não foi possível publicar: ${error.message}`;
        formMessage.dataset.state = "error";
    } finally {
        submitButton.disabled = false;
    }
});

loadListings();
