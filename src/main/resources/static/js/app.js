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

const photoInput = document.querySelector("#photo-input");
const photoDropzone = document.querySelector("#photo-dropzone");
const photoPreview = document.querySelector("#photo-preview");
const photoPreviewImg = document.querySelector("#photo-preview-img");
const photoPreviewName = document.querySelector("#photo-preview-name");
const photoPreviewSize = document.querySelector("#photo-preview-size");
const photoRemoveBtn = document.querySelector("#photo-remove-btn");

const listingModal = document.querySelector("#listing-modal");
const modalClose = document.querySelector("#modal-close");
const modalMedia = document.querySelector("#modal-media");
const modalCategory = document.querySelector("#modal-category");
const modalDate = document.querySelector("#modal-date");
const modalTitle = document.querySelector("#modal-title");
const modalPrice = document.querySelector("#modal-price");
const modalUnit = document.querySelector("#modal-unit");
const modalTotal = document.querySelector("#modal-total");
const modalDescription = document.querySelector("#modal-description");
const modalLocation = document.querySelector("#modal-location");
const modalQuantity = document.querySelector("#modal-quantity");
const modalSeller = document.querySelector("#modal-seller");
const modalCopyLink = document.querySelector("#modal-copy-link");
const modalWhatsapp = document.querySelector("#modal-whatsapp");

const MAX_PHOTO_BYTES = 5 * 1024 * 1024;
const ALLOWED_PHOTO_TYPES = new Set(["image/jpeg", "image/png", "image/webp"]);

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
let selectedPhotoFile = null;
let previewObjectUrl = null;
let currentModalAnuncioId = null;
const anunciosById = new Map();

const priceFormatter = new Intl.NumberFormat("pt-BR", {
    style: "currency",
    currency: "BRL"
});

const dateFormatter = new Intl.DateTimeFormat("pt-BR", {
    day: "2-digit",
    month: "short",
    year: "numeric"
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

function buildWhatsappUrl(anuncio) {
    const phone = String(anuncio.whatsapp ?? "").replace(/\D/g, "");
    const message = encodeURIComponent(`Olá! Tenho interesse no anúncio: ${anuncio.titulo}`);
    return `https://wa.me/${phone}?text=${message}`;
}

function formatFileSize(bytes) {
    if (bytes < 1024 * 1024) {
        return `${Math.max(1, Math.round(bytes / 1024))} KB`;
    }
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function renderCardMedia(anuncio, showCategoryBadge = true) {
    const category = escapeHtml(anuncio.categoria);
    const style = categoryStyles[anuncio.categoria] ?? "art-retalhos";
    const letter = categoryLetters[anuncio.categoria] ?? "M";
    const badgeHtml = showCategoryBadge ? `<span class="card-category">${category}</span>` : "";

    if (anuncio.imagemUrl) {
        return `
            <div class="card-art has-photo">
                <img class="card-photo" src="${escapeHtml(anuncio.imagemUrl)}" alt="${escapeHtml(anuncio.titulo)}" loading="lazy">
                ${badgeHtml}
            </div>`;
    }

    return `
        <div class="card-art ${style}" aria-hidden="true">
            <span>${letter}</span>
            ${badgeHtml}
        </div>`;
}

function createCard(anuncio) {
    const whatsappUrl = buildWhatsappUrl(anuncio);
    const location = `${anuncio.cidade} - ${anuncio.estado}`;

    return `
        <article class="listing-card" data-anuncio-id="${anuncio.id}" tabindex="0" role="button" aria-label="Ver detalhes de ${escapeHtml(anuncio.titulo)}">
            ${renderCardMedia(anuncio, true)}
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

function openListingModal(anuncio) {
    if (!listingModal) return;
    currentModalAnuncioId = anuncio.id;

    modalMedia.innerHTML = renderCardMedia(anuncio, false);
    modalCategory.textContent = anuncio.categoria;
    modalDate.textContent = anuncio.criadoEm
        ? `Publicado em ${dateFormatter.format(new Date(anuncio.criadoEm))}`
        : "";
    modalTitle.textContent = anuncio.titulo;
    modalPrice.textContent = priceFormatter.format(anuncio.preco);
    modalUnit.textContent = `por ${anuncio.unidade}`;

    const totalLote = Number(anuncio.preco) * Number(anuncio.quantidade);
    modalTotal.textContent = Number.isFinite(totalLote) ? priceFormatter.format(totalLote) : "Sob consulta";

    modalDescription.textContent = anuncio.descricao;
    modalLocation.textContent = `${anuncio.cidade} - ${anuncio.estado}`;
    modalQuantity.textContent = `${anuncio.quantidade} ${anuncio.unidade}`;
    modalSeller.textContent = anuncio.vendedor;
    modalWhatsapp.href = buildWhatsappUrl(anuncio);
    modalCopyLink.textContent = "Copiar link";

    if (!listingModal.open) {
        listingModal.showModal();
    }
}

function closeListingModal() {
    if (listingModal?.open) {
        listingModal.close();
    }
    currentModalAnuncioId = null;
}

function clearPhotoSelection() {
    selectedPhotoFile = null;
    if (photoInput) photoInput.value = "";
    if (previewObjectUrl) {
        URL.revokeObjectURL(previewObjectUrl);
        previewObjectUrl = null;
    }
    if (photoPreview) photoPreview.hidden = true;
    if (photoDropzone) photoDropzone.hidden = false;
}

async function optimizePhotoIfNeeded(file) {
    if (file.size <= 1.2 * 1024 * 1024) {
        return file;
    }
    try {
        const bitmap = await createImageBitmap(file);
        const maxSide = 1400;
        const scale = Math.min(1, maxSide / Math.max(bitmap.width, bitmap.height));
        const width = Math.round(bitmap.width * scale);
        const height = Math.round(bitmap.height * scale);

        const canvas = document.createElement("canvas");
        canvas.width = width;
        canvas.height = height;
        const ctx = canvas.getContext("2d");
        ctx.drawImage(bitmap, 0, 0, width, height);
        bitmap.close();

        const blob = await new Promise((resolve) => canvas.toBlob(resolve, "image/jpeg", 0.85));
        if (!blob || blob.size >= file.size) {
            return file;
        }
        return new File([blob], file.name.replace(/\.[^.]+$/, ".jpg"), { type: "image/jpeg" });
    } catch {
        return file;
    }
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
        anunciosById.clear();
        anuncios.forEach((item) => anunciosById.set(String(item.id), item));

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

async function openAnuncioFromUrlIfPresent() {
    const idParam = new URLSearchParams(window.location.search).get("anuncio");
    if (!idParam) return;
    try {
        const response = await fetch(`/api/anuncios/${encodeURIComponent(idParam)}`);
        if (!response.ok) return;
        const anuncio = await response.json();
        openListingModal(anuncio);
    } catch {
        // Ignora silenciosamente caso o anúncio da URL não exista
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

listingGrid.addEventListener("click", (event) => {
    if (event.target.closest(".whatsapp-link")) return;
    const card = event.target.closest(".listing-card");
    if (!card) return;
    const anuncio = anunciosById.get(card.dataset.anuncioId);
    if (anuncio) openListingModal(anuncio);
});

listingGrid.addEventListener("keydown", (event) => {
    if (event.key !== "Enter" && event.key !== " ") return;
    const card = event.target.closest(".listing-card");
    if (!card || event.target.closest(".whatsapp-link")) return;
    event.preventDefault();
    const anuncio = anunciosById.get(card.dataset.anuncioId);
    if (anuncio) openListingModal(anuncio);
});

if (modalClose) {
    modalClose.addEventListener("click", closeListingModal);
}
if (listingModal) {
    listingModal.addEventListener("click", (event) => {
        if (event.target === listingModal) closeListingModal();
    });
}
if (modalCopyLink) {
    modalCopyLink.addEventListener("click", async () => {
        if (!currentModalAnuncioId) return;
        const shareUrl = `${window.location.origin}/?anuncio=${currentModalAnuncioId}`;
        try {
            await navigator.clipboard.writeText(shareUrl);
            modalCopyLink.textContent = "Link copiado!";
        } catch {
            modalCopyLink.textContent = shareUrl;
        }
        setTimeout(() => {
            modalCopyLink.textContent = "Copiar link";
        }, 2200);
    });
}

if (photoInput) {
    photoInput.addEventListener("change", () => {
        const file = photoInput.files?.[0];
        if (!file) {
            clearPhotoSelection();
            return;
        }
        if (!ALLOWED_PHOTO_TYPES.has(file.type)) {
            clearPhotoSelection();
            formMessage.textContent = "Formato inválido. Escolha uma imagem JPG, PNG ou WebP.";
            formMessage.dataset.state = "error";
            return;
        }
        if (file.size > MAX_PHOTO_BYTES) {
            clearPhotoSelection();
            formMessage.textContent = "A imagem selecionada excede 5 MB. Escolha um arquivo menor.";
            formMessage.dataset.state = "error";
            return;
        }

        if (previewObjectUrl) URL.revokeObjectURL(previewObjectUrl);
        selectedPhotoFile = file;
        previewObjectUrl = URL.createObjectURL(file);
        photoPreviewImg.src = previewObjectUrl;
        photoPreviewName.textContent = file.name;
        photoPreviewSize.textContent = formatFileSize(file.size);
        photoPreview.hidden = false;
        photoDropzone.hidden = true;
        if (formMessage.dataset.state === "error") {
            formMessage.textContent = "Seus dados ficam visíveis para quem acessar o anúncio.";
            delete formMessage.dataset.state;
        }
    });
}

if (photoRemoveBtn) {
    photoRemoveBtn.addEventListener("click", clearPhotoSelection);
}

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

        const created = await response.json();
        let photoWarning = "";

        if (selectedPhotoFile && created?.id) {
            formMessage.textContent = "Enviando foto do material...";
            const readyFile = await optimizePhotoIfNeeded(selectedPhotoFile);
            const uploadData = new FormData();
            uploadData.append("arquivo", readyFile);

            const uploadResponse = await fetch(`/api/anuncios/${created.id}/imagem`, {
                method: "POST",
                body: uploadData
            });
            if (!uploadResponse.ok) {
                const uploadError = await uploadResponse.json().catch(() => null);
                photoWarning = uploadError?.message || "não foi possível salvar a foto.";
            }
        }

        listingForm.reset();
        clearPhotoSelection();
        if (photoWarning) {
            formMessage.textContent = `Anúncio publicado, mas ${photoWarning}`;
            formMessage.dataset.state = "error";
        } else {
            formMessage.textContent = "Anúncio publicado! Ele já está no mural.";
            formMessage.dataset.state = "success";
        }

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

loadListings().then(openAnuncioFromUrlIfPresent);
