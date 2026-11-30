const listingGrid = document.querySelector("#listing-grid");
const searchInput = document.querySelector("#search-input");
const stateFilter = document.querySelector("#state-filter");
const metalFilter = document.querySelector("#metal-filter");
const conditionFilter = document.querySelector("#condition-filter");
const sortFilter = document.querySelector("#sort-filter");
const showSoldFilter = document.querySelector("#show-sold-filter");
const clearFiltersBtn = document.querySelector("#clear-filters-btn");
const searchButton = document.querySelector("#search-button");
const resultsCount = document.querySelector("#results-count");
const loadError = document.querySelector("#load-error");
const listingForm = document.querySelector("#listing-form");
const formMessage = document.querySelector("#form-message");
const artIndex = document.querySelector("#art-index");
const categoryButtons = [...document.querySelectorAll(".filter-chip")];

const managementCodeBox = document.querySelector("#management-code-box");
const managementCodeValue = document.querySelector("#management-code-value");
const copyManagementCodeBtn = document.querySelector("#copy-management-code-btn");

const paginationBar = document.querySelector("#pagination-bar");
const prevPageBtn = document.querySelector("#prev-page-btn");
const nextPageBtn = document.querySelector("#next-page-btn");
const paginationInfo = document.querySelector("#pagination-info");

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
const modalStatusBadge = document.querySelector("#modal-status-badge");
const modalDate = document.querySelector("#modal-date");
const modalTitle = document.querySelector("#modal-title");
const modalPrice = document.querySelector("#modal-price");
const modalUnit = document.querySelector("#modal-unit");
const modalTotal = document.querySelector("#modal-total");
const modalDescription = document.querySelector("#modal-description");
const modalMetal = document.querySelector("#modal-metal");
const modalCondition = document.querySelector("#modal-condition");
const modalDelivery = document.querySelector("#modal-delivery");
const modalLocation = document.querySelector("#modal-location");
const modalQuantity = document.querySelector("#modal-quantity");
const modalSeller = document.querySelector("#modal-seller");
const modalCopyLink = document.querySelector("#modal-copy-link");
const modalWhatsapp = document.querySelector("#modal-whatsapp");

const modalManage = document.querySelector("#modal-manage");
const manageCodeInput = document.querySelector("#manage-code-input");
const manageToggleStatusBtn = document.querySelector("#manage-toggle-status-btn");
const manageDeleteBtn = document.querySelector("#manage-delete-btn");
const manageFeedback = document.querySelector("#manage-feedback");

const PAGE_SIZE = 9;
const MAX_PHOTO_BYTES = 5 * 1024 * 1024;
const ALLOWED_PHOTO_TYPES = new Set(["image/jpeg", "image/png", "image/webp"]);
const LOCAL_CODES_KEY = "metalnexo_codigos_v1";
const API_BASE_URL = (
    window.METALNEXO_API_BASE
    || document.querySelector('meta[name="metalnexo-api-url"]')?.content
    || ""
).trim().replace(/\/+$/, "");

function apiUrl(path) {
    return `${API_BASE_URL}${path}`;
}

function mediaUrl(url) {
    if (!url) return "";
    if (/^https?:\/\//i.test(url)) return url;
    return `${API_BASE_URL}${url}`;
}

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
let currentPage = 0;
let activeRequestController = null;
let selectedPhotoFile = null;
let previewObjectUrl = null;
let currentModalAnuncio = null;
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

function getSavedCodes() {
    try {
        return JSON.parse(localStorage.getItem(LOCAL_CODES_KEY) || "{}");
    } catch {
        return {};
    }
}

function saveManagementCodeLocally(id, codigo) {
    if (!id || !codigo) return;
    try {
        const codes = getSavedCodes();
        codes[String(id)] = codigo;
        localStorage.setItem(LOCAL_CODES_KEY, JSON.stringify(codes));
    } catch {
        // Ignora caso localStorage esteja indisponível
    }
}

function removeSavedCodeLocally(id) {
    try {
        const codes = getSavedCodes();
        delete codes[String(id)];
        localStorage.setItem(LOCAL_CODES_KEY, JSON.stringify(codes));
    } catch {
        // Ignora caso localStorage esteja indisponível
    }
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

function renderCardMedia(anuncio, showBadges = true) {
    const category = escapeHtml(anuncio.categoria);
    const style = categoryStyles[anuncio.categoria] ?? "art-retalhos";
    const letter = categoryLetters[anuncio.categoria] ?? "M";
    const badgeHtml = showBadges ? `<span class="card-category">${category}</span>` : "";
    const soldBadgeHtml = showBadges && anuncio.status === "VENDIDO"
        ? '<span class="card-sold-badge">Vendido</span>'
        : "";

    if (anuncio.imagemUrl) {
        return `
            <div class="card-art has-photo">
                <img class="card-photo" src="${escapeHtml(mediaUrl(anuncio.imagemUrl))}" alt="${escapeHtml(anuncio.titulo)}" loading="lazy">
                ${badgeHtml}
                ${soldBadgeHtml}
            </div>`;
    }

    return `
        <div class="card-art ${style}" aria-hidden="true">
            <span>${letter}</span>
            ${badgeHtml}
            ${soldBadgeHtml}
        </div>`;
}

function renderCardTags(anuncio) {
    const tags = [anuncio.tipoMetal, anuncio.condicao].filter(Boolean);
    if (!tags.length) return "";
    return `<div class="card-tags">${tags.map((tag) => `<span class="card-tag">${escapeHtml(tag)}</span>`).join("")}</div>`;
}

function createCard(anuncio) {
    const isSold = anuncio.status === "VENDIDO";
    const whatsappUrl = buildWhatsappUrl(anuncio);
    const location = `${anuncio.cidade} - ${anuncio.estado}`;
    const actionHtml = isSold
        ? '<span class="whatsapp-link">Lote vendido</span>'
        : `<a class="whatsapp-link" href="${whatsappUrl}" target="_blank" rel="noopener noreferrer" aria-label="Conversar com ${escapeHtml(anuncio.vendedor)} pelo WhatsApp">↗ WhatsApp</a>`;

    return `
        <article class="listing-card${isSold ? " is-sold" : ""}" data-anuncio-id="${anuncio.id}" tabindex="0" role="button" aria-label="Ver detalhes de ${escapeHtml(anuncio.titulo)}">
            ${renderCardMedia(anuncio, true)}
            <div class="card-body">
                <div class="card-title-row">
                    <h3 class="card-title">${escapeHtml(anuncio.titulo)}</h3>
                    <div class="card-price">${priceFormatter.format(anuncio.preco)}<small>por ${escapeHtml(anuncio.unidade)}</small></div>
                </div>
                <p class="card-description">${escapeHtml(anuncio.descricao)}</p>
                ${renderCardTags(anuncio)}
                <div class="card-meta">
                    <span class="card-location"><span aria-hidden="true">⌖</span>${escapeHtml(location)}</span>
                    <span class="card-quantity">${escapeHtml(anuncio.quantidade)} ${escapeHtml(anuncio.unidade)}</span>
                </div>
                <div class="card-footer">
                    <span class="seller-name">${escapeHtml(anuncio.vendedor)}</span>
                    ${actionHtml}
                </div>
            </div>
        </article>`;
}

function renderModalStatus(anuncio) {
    const isSold = anuncio.status === "VENDIDO";
    if (modalStatusBadge) {
        modalStatusBadge.hidden = !isSold;
    }
    if (modalWhatsapp) {
        modalWhatsapp.href = buildWhatsappUrl(anuncio);
        modalWhatsapp.innerHTML = isSold
            ? 'Consultar vendedor <span aria-hidden="true">↗</span>'
            : 'Conversar no WhatsApp <span aria-hidden="true">↗</span>';
    }
    if (manageToggleStatusBtn) {
        manageToggleStatusBtn.textContent = isSold ? "Reativar anúncio" : "Marcar como vendido";
    }
}

function openListingModal(anuncio) {
    if (!listingModal) return;
    currentModalAnuncio = anuncio;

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
    if (modalMetal) modalMetal.textContent = anuncio.tipoMetal || "Não informado";
    if (modalCondition) modalCondition.textContent = anuncio.condicao || "Não informada";
    if (modalDelivery) modalDelivery.textContent = anuncio.modalidadeEntrega || "A combinar";
    modalLocation.textContent = `${anuncio.cidade} - ${anuncio.estado}`;
    modalQuantity.textContent = `${anuncio.quantidade} ${anuncio.unidade}`;
    modalSeller.textContent = anuncio.vendedor;
    modalCopyLink.textContent = "Copiar link";

    renderModalStatus(anuncio);

    if (modalManage) modalManage.open = false;
    if (manageFeedback) {
        manageFeedback.textContent = "";
        delete manageFeedback.dataset.state;
    }
    if (manageCodeInput) {
        const savedCode = getSavedCodes()[String(anuncio.id)] || "";
        manageCodeInput.value = savedCode;
    }

    if (!listingModal.open) {
        listingModal.showModal();
    }
}

function closeListingModal() {
    if (listingModal?.open) {
        listingModal.close();
    }
    currentModalAnuncio = null;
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

function hasActiveFilters() {
    return Boolean(
        searchInput.value.trim()
        || selectedCategory
        || (stateFilter && stateFilter.value)
        || (metalFilter && metalFilter.value)
        || (conditionFilter && conditionFilter.value)
        || (showSoldFilter && showSoldFilter.checked)
        || (sortFilter && sortFilter.value !== "recentes")
    );
}

function updateClearFiltersVisibility() {
    if (clearFiltersBtn) {
        clearFiltersBtn.hidden = !hasActiveFilters();
    }
}

function renderPagination(pageData) {
    if (!paginationBar) return;
    if (!pageData || pageData.totalPaginas <= 1) {
        paginationBar.hidden = true;
        return;
    }
    paginationBar.hidden = false;
    prevPageBtn.disabled = !pageData.temAnterior;
    nextPageBtn.disabled = !pageData.temProxima;
    paginationInfo.textContent = `Página ${pageData.pagina + 1} de ${pageData.totalPaginas}`;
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

    updateClearFiltersVisibility();
    loadError.hidden = true;
    listingGrid.innerHTML = '<div class="loading-state">Carregando materiais<span>.</span><span>.</span><span>.</span></div>';

    const params = new URLSearchParams();
    const searchTerm = searchInput.value.trim();
    const selectedState = stateFilter ? stateFilter.value.trim() : "";
    const selectedMetal = metalFilter ? metalFilter.value.trim() : "";
    const selectedCondition = conditionFilter ? conditionFilter.value.trim() : "";
    const selectedSort = sortFilter ? sortFilter.value.trim() : "recentes";
    const includeSold = Boolean(showSoldFilter && showSoldFilter.checked);

    if (searchTerm) params.set("busca", searchTerm);
    if (selectedCategory) params.set("categoria", selectedCategory);
    if (selectedState) params.set("estado", selectedState);
    if (selectedMetal) params.set("tipoMetal", selectedMetal);
    if (selectedCondition) params.set("condicao", selectedCondition);
    if (includeSold) params.set("incluirVendidos", "true");
    if (selectedSort) params.set("ordenar", selectedSort);
    params.set("pagina", String(currentPage));
    params.set("tamanho", String(PAGE_SIZE));

    try {
        const response = await fetch(apiUrl(`/api/anuncios/paginado?${params.toString()}`), { signal: controller.signal });
        if (!response.ok) throw new Error("Não foi possível carregar os anúncios.");
        const pageData = await response.json();
        const anuncios = pageData.itens ?? [];
        const totalItens = pageData.totalItens ?? anuncios.length;

        anunciosById.clear();
        anuncios.forEach((item) => anunciosById.set(String(item.id), item));

        resultsCount.textContent = `${totalItens} ${totalItens === 1 ? "anúncio" : "anúncios"}`;
        if (artIndex && !hasActiveFilters()) {
            const total = String(totalItens).padStart(2, "0");
            artIndex.textContent = totalItens > 0 ? `01 — ${total}` : "00 — 00";
        }
        listingGrid.innerHTML = anuncios.length
            ? anuncios.map(createCard).join("")
            : '<div class="empty-state"><strong>Nenhum material por aqui ainda.</strong>Tente ajustar os filtros ou a busca.</div>';
        renderPagination(pageData);
    } catch (error) {
        if (error.name === "AbortError") return;
        listingGrid.innerHTML = "";
        if (paginationBar) paginationBar.hidden = true;
        loadError.textContent = `${error.message} Se o backend estiver em plano gratuito, aguarde alguns segundos para ele inicializar e tente novamente.`;
        loadError.hidden = false;
        resultsCount.textContent = "";
    } finally {
        if (activeRequestController === controller) {
            activeRequestController = null;
        }
    }
}

function reloadFromFirstPage() {
    currentPage = 0;
    loadListings();
}

function resetAllFilters() {
    selectedCategory = "";
    currentPage = 0;
    categoryButtons.forEach((item) => item.classList.toggle("selected", !item.dataset.category));
    searchInput.value = "";
    if (stateFilter) stateFilter.value = "";
    if (metalFilter) metalFilter.value = "";
    if (conditionFilter) conditionFilter.value = "";
    if (showSoldFilter) showSoldFilter.checked = false;
    if (sortFilter) sortFilter.value = "recentes";
}

async function openAnuncioFromUrlIfPresent() {
    const idParam = new URLSearchParams(window.location.search).get("anuncio");
    if (!idParam) return;
    try {
        const response = await fetch(apiUrl(`/api/anuncios/${encodeURIComponent(idParam)}`));
        if (!response.ok) return;
        const anuncio = await response.json();
        openListingModal(anuncio);
    } catch {
        // Ignora silenciosamente caso o anúncio da URL não exista
    }
}

searchButton.addEventListener("click", reloadFromFirstPage);
searchInput.addEventListener("keydown", (event) => {
    if (event.key === "Enter") reloadFromFirstPage();
});
if (stateFilter) stateFilter.addEventListener("change", reloadFromFirstPage);
if (metalFilter) metalFilter.addEventListener("change", reloadFromFirstPage);
if (conditionFilter) conditionFilter.addEventListener("change", reloadFromFirstPage);
if (showSoldFilter) showSoldFilter.addEventListener("change", reloadFromFirstPage);
if (sortFilter) sortFilter.addEventListener("change", reloadFromFirstPage);
if (clearFiltersBtn) {
    clearFiltersBtn.addEventListener("click", () => {
        resetAllFilters();
        loadListings();
    });
}
if (prevPageBtn) {
    prevPageBtn.addEventListener("click", () => {
        if (currentPage > 0) {
            currentPage -= 1;
            loadListings();
            document.querySelector("#anuncios").scrollIntoView({ behavior: "smooth" });
        }
    });
}
if (nextPageBtn) {
    nextPageBtn.addEventListener("click", () => {
        currentPage += 1;
        loadListings();
        document.querySelector("#anuncios").scrollIntoView({ behavior: "smooth" });
    });
}
categoryButtons.forEach((button) => {
    button.addEventListener("click", () => {
        selectedCategory = button.dataset.category;
        categoryButtons.forEach((item) => item.classList.toggle("selected", item === button));
        reloadFromFirstPage();
    });
});

listingGrid.addEventListener("click", (event) => {
    if (event.target.closest("a.whatsapp-link")) return;
    const card = event.target.closest(".listing-card");
    if (!card) return;
    const anuncio = anunciosById.get(card.dataset.anuncioId);
    if (anuncio) openListingModal(anuncio);
});

listingGrid.addEventListener("keydown", (event) => {
    if (event.key !== "Enter" && event.key !== " ") return;
    const card = event.target.closest(".listing-card");
    if (!card || event.target.closest("a.whatsapp-link")) return;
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
        if (!currentModalAnuncio) return;
        const shareUrl = `${window.location.origin}/?anuncio=${currentModalAnuncio.id}`;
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

if (copyManagementCodeBtn) {
    copyManagementCodeBtn.addEventListener("click", async () => {
        const code = managementCodeValue?.textContent?.trim();
        if (!code) return;
        try {
            await navigator.clipboard.writeText(code);
            copyManagementCodeBtn.textContent = "Código copiado!";
        } catch {
            copyManagementCodeBtn.textContent = code;
        }
        setTimeout(() => {
            copyManagementCodeBtn.textContent = "Copiar código";
        }, 2200);
    });
}

if (manageToggleStatusBtn) {
    manageToggleStatusBtn.addEventListener("click", async () => {
        if (!currentModalAnuncio) return;
        const codigo = manageCodeInput?.value?.trim();
        if (!codigo) {
            manageFeedback.textContent = "Digite o código de gerenciamento do anúncio.";
            manageFeedback.dataset.state = "error";
            manageCodeInput?.focus();
            return;
        }

        const novoStatus = currentModalAnuncio.status === "VENDIDO" ? "ATIVO" : "VENDIDO";
        manageToggleStatusBtn.disabled = true;
        manageDeleteBtn.disabled = true;
        manageFeedback.textContent = "Atualizando status...";
        delete manageFeedback.dataset.state;

        try {
            const response = await fetch(apiUrl(`/api/anuncios/${currentModalAnuncio.id}/status`), {
                method: "PATCH",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ codigo, status: novoStatus })
            });
            if (!response.ok) {
                const details = await response.json().catch(() => null);
                throw new Error(details?.message || "Não foi possível atualizar o status.");
            }
            const atualizado = await response.json();
            currentModalAnuncio = atualizado;
            saveManagementCodeLocally(atualizado.id, codigo);
            renderModalStatus(atualizado);
            manageFeedback.textContent = novoStatus === "VENDIDO"
                ? "Anúncio marcado como vendido!"
                : "Anúncio reativado no mural!";
            manageFeedback.dataset.state = "success";
            await loadListings();
        } catch (error) {
            manageFeedback.textContent = error.message;
            manageFeedback.dataset.state = "error";
        } finally {
            manageToggleStatusBtn.disabled = false;
            manageDeleteBtn.disabled = false;
        }
    });
}

if (manageDeleteBtn) {
    manageDeleteBtn.addEventListener("click", async () => {
        if (!currentModalAnuncio) return;
        const codigo = manageCodeInput?.value?.trim();
        if (!codigo) {
            manageFeedback.textContent = "Digite o código de gerenciamento para excluir.";
            manageFeedback.dataset.state = "error";
            manageCodeInput?.focus();
            return;
        }
        if (!window.confirm(`Tem certeza que deseja excluir o anúncio "${currentModalAnuncio.titulo}"? Esta ação não pode ser desfeita.`)) {
            return;
        }

        manageToggleStatusBtn.disabled = true;
        manageDeleteBtn.disabled = true;
        manageFeedback.textContent = "Excluindo anúncio...";
        delete manageFeedback.dataset.state;

        try {
            const response = await fetch(apiUrl(`/api/anuncios/${currentModalAnuncio.id}`), {
                method: "DELETE",
                headers: { "X-Codigo-Gerenciamento": codigo }
            });
            if (!response.ok) {
                const details = await response.json().catch(() => null);
                throw new Error(details?.message || "Não foi possível excluir o anúncio.");
            }
            removeSavedCodeLocally(currentModalAnuncio.id);
            closeListingModal();
            await loadListings();
        } catch (error) {
            manageFeedback.textContent = error.message;
            manageFeedback.dataset.state = "error";
        } finally {
            manageToggleStatusBtn.disabled = false;
            manageDeleteBtn.disabled = false;
        }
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
    if (managementCodeBox) managementCodeBox.hidden = true;
    formMessage.textContent = "Publicando seu anúncio...";
    formMessage.dataset.state = "loading";

    try {
        const response = await fetch(apiUrl("/api/anuncios"), {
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

            const uploadResponse = await fetch(apiUrl(`/api/anuncios/${created.id}/imagem`), {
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

        if (created?.codigoGerenciamento && managementCodeBox && managementCodeValue) {
            saveManagementCodeLocally(created.id, created.codigoGerenciamento);
            managementCodeValue.textContent = created.codigoGerenciamento;
            managementCodeBox.hidden = false;
        }

        resetAllFilters();
        await loadListings();
        if (managementCodeBox && !managementCodeBox.hidden) {
            managementCodeBox.scrollIntoView({ behavior: "smooth", block: "center" });
        } else {
            document.querySelector("#anuncios").scrollIntoView({ behavior: "smooth" });
        }
    } catch (error) {
        formMessage.textContent = `Não foi possível publicar: ${error.message}`;
        formMessage.dataset.state = "error";
    } finally {
        submitButton.disabled = false;
    }
});

loadListings().then(openAnuncioFromUrlIfPresent);
