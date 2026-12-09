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
const manageCodeLabel = document.querySelector("#manage-code-label");
const manageOwnerNote = document.querySelector("#manage-owner-note");
const manageCodeInput = document.querySelector("#manage-code-input");
const manageToggleStatusBtn = document.querySelector("#manage-toggle-status-btn");
const manageExtendPremiumBtn = document.querySelector("#manage-extend-premium-btn");
const manageDeleteBtn = document.querySelector("#manage-delete-btn");
const manageFeedback = document.querySelector("#manage-feedback");
const modalPricing = document.querySelector("#modal-pricing");
const modalPricingLocked = document.querySelector("#modal-pricing-locked");
const modalUnlockPriceBtn = document.querySelector("#modal-unlock-price-btn");
const modalPremiumBadge = document.querySelector("#modal-premium-badge");
const modalValidityStrip = document.querySelector("#modal-validity-strip");
const formValidityNote = document.querySelector("#form-validity-note");
const managementExpiryInfo = document.querySelector("#management-expiry-info");

const openPremiumBtn = document.querySelector("#open-premium-btn");
const openMyListingsBtn = document.querySelector("#open-my-listings-btn");
const myListingsAlertBadge = document.querySelector("#my-listings-alert-badge");
const expirationAlertBanner = document.querySelector("#expiration-alert-banner");
const expirationAlertTitle = document.querySelector("#expiration-alert-title");
const expirationAlertText = document.querySelector("#expiration-alert-text");
const alertOpenMyListingsBtn = document.querySelector("#alert-open-my-listings-btn");
const alertOpenPremiumBtn = document.querySelector("#alert-open-premium-btn");

const myListingsModal = document.querySelector("#my-listings-modal");
const myListingsClose = document.querySelector("#my-listings-close");
const myListingsSummary = document.querySelector("#my-listings-summary");
const myListingsList = document.querySelector("#my-listings-list");

const premiumModal = document.querySelector("#premium-modal");
const premiumModalClose = document.querySelector("#premium-modal-close");
const premiumModalSubtitle = document.querySelector("#premium-modal-subtitle");
const planBasicDays = document.querySelector("#plan-basic-days");
const planBasicWarn = document.querySelector("#plan-basic-warn");
const planBasicGrace = document.querySelector("#plan-basic-grace");
const planPremiumPrice = document.querySelector("#plan-premium-price");
const planPremiumDays = document.querySelector("#plan-premium-days");
const premiumFeedback = document.querySelector("#premium-feedback");
const subscribePremiumBtn = document.querySelector("#subscribe-premium-btn");

const authGuestActions = document.querySelector("#auth-guest-actions");
const authUserActions = document.querySelector("#auth-user-actions");
const userPillBadge = document.querySelector("#user-pill-badge");
const userPillName = document.querySelector("#user-pill-name");
const openLoginBtn = document.querySelector("#open-login-btn");
const openRegisterBtn = document.querySelector("#open-register-btn");
const logoutBtn = document.querySelector("#logout-btn");
const priceGateBanner = document.querySelector("#price-gate-banner");
const bannerRegisterBtn = document.querySelector("#banner-register-btn");
const bannerLoginBtn = document.querySelector("#banner-login-btn");

const authModal = document.querySelector("#auth-modal");
const authModalClose = document.querySelector("#auth-modal-close");
const authTabLogin = document.querySelector("#auth-tab-login");
const authTabRegister = document.querySelector("#auth-tab-register");
const loginForm = document.querySelector("#login-form");
const loginFeedback = document.querySelector("#login-feedback");
const loginSubmitBtn = document.querySelector("#login-submit-btn");
const switchToRegisterBtn = document.querySelector("#switch-to-register-btn");
const registerForm = document.querySelector("#register-form");
const registerFeedback = document.querySelector("#register-feedback");
const registerSubmitBtn = document.querySelector("#register-submit-btn");
const switchToLoginBtn = document.querySelector("#switch-to-login-btn");
const accountTypeCards = [...document.querySelectorAll(".account-type-card")];
const registerPerfilSelect = document.querySelector("#register-perfil");
const registerDocumentLabel = document.querySelector("#register-document-label span");
const registerDocumentoInput = document.querySelector("#register-documento");
const registerNameLabel = document.querySelector("#register-name-label span");
const registerNomeInput = document.querySelector("#register-nome");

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
let currentUser = null;
let pendingUnlockAnuncioId = null;
let plansConfig = {
    diasBasico: 15,
    diasPremium: 60,
    diasAvisoPrevio: 3,
    diasCarenciaExclusao: 3,
    precoPremiumMensal: "29.90",
    checkoutConfigurado: false,
    checkoutUrl: ""
};
let myListingsCache = null;
const anunciosById = new Map();

const ACCOUNT_PROFILE_OPTIONS = {
    EMPRESA: [
        { value: "CNPJ_ME", label: "Microempresa (ME) — CNPJ" },
        { value: "CNPJ_EMPRESA", label: "Empresa (CNPJ / EPP / Ltda)" }
    ],
    INDIVIDUAL: [
        { value: "MEI", label: "MEI — Microempreendedor Individual" },
        { value: "CPF", label: "Pessoa Física (CPF)" }
    ]
};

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
    const premiumBadgeHtml = showBadges && anuncio.planoAnuncio === "PREMIUM"
        ? '<span class="card-premium-badge">★ Premium</span>'
        : "";

    if (anuncio.imagemUrl) {
        return `
            <div class="card-art has-photo">
                <img class="card-photo" src="${escapeHtml(mediaUrl(anuncio.imagemUrl))}" alt="${escapeHtml(anuncio.titulo)}" loading="lazy">
                ${badgeHtml}
                ${soldBadgeHtml}
                ${premiumBadgeHtml}
            </div>`;
    }

    return `
        <div class="card-art ${style}" aria-hidden="true">
            <span>${letter}</span>
            ${badgeHtml}
            ${soldBadgeHtml}
            ${premiumBadgeHtml}
        </div>`;
}

function renderCardTags(anuncio) {
    const pills = [];
    if (anuncio.vendedorTipoConta) {
        pills.push(`<span class="card-tag card-tag-account">${escapeHtml(anuncio.vendedorTipoConta)}</span>`);
    }
    [anuncio.tipoMetal, anuncio.condicao].filter(Boolean).forEach((tag) => {
        pills.push(`<span class="card-tag">${escapeHtml(tag)}</span>`);
    });
    if (anuncio.status === "ATIVO" && anuncio.expiraEm) {
        const dias = Number(anuncio.diasRestantes ?? 0);
        const cls = anuncio.emAvisoExpiracao ? "card-tag card-tag-warning" : "card-tag card-tag-expiry";
        const label = dias <= 1 ? "Expira hoje" : `${dias}d restantes`;
        pills.push(`<span class="${cls}">⏳ ${escapeHtml(label)}</span>`);
    }
    if (!pills.length) return "";
    return `<div class="card-tags">${pills.join("")}</div>`;
}

function createCard(anuncio) {
    const isSold = anuncio.status === "VENDIDO";
    const priceHidden = Boolean(anuncio.precoOculto || anuncio.preco === null || anuncio.preco === undefined);
    const whatsappUrl = buildWhatsappUrl(anuncio);
    const location = `${anuncio.cidade} - ${anuncio.estado}`;
    const actionHtml = isSold
        ? '<span class="whatsapp-link">Lote vendido</span>'
        : `<a class="whatsapp-link" href="${whatsappUrl}" target="_blank" rel="noopener noreferrer" aria-label="Conversar com ${escapeHtml(anuncio.vendedor)} pelo WhatsApp">↗ WhatsApp</a>`;
    const priceHtml = priceHidden
        ? `<button class="card-price-locked" type="button" data-unlock-price="true" aria-label="Entrar ou criar conta para ver o valor de ${escapeHtml(anuncio.titulo)}">🔒 Ver valor<small>Entre ou crie conta</small></button>`
        : `<div class="card-price">${priceFormatter.format(anuncio.preco)}<small>por ${escapeHtml(anuncio.unidade)}</small></div>`;

    return `
        <article class="listing-card${isSold ? " is-sold" : ""}" data-anuncio-id="${anuncio.id}" tabindex="0" role="button" aria-label="Ver detalhes de ${escapeHtml(anuncio.titulo)}">
            ${renderCardMedia(anuncio, true)}
            <div class="card-body">
                <div class="card-title-row">
                    <h3 class="card-title">${escapeHtml(anuncio.titulo)}</h3>
                    ${priceHtml}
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

function formatShortDate(iso) {
    if (!iso) return "";
    return dateFormatter.format(new Date(iso));
}

function renderModalValidity(anuncio) {
    if (modalPremiumBadge) {
        modalPremiumBadge.hidden = anuncio.planoAnuncio !== "PREMIUM";
    }
    if (!modalValidityStrip) return;
    modalValidityStrip.className = "modal-validity-strip";

    if (!anuncio.expiraEm) {
        modalValidityStrip.hidden = true;
        return;
    }

    modalValidityStrip.hidden = false;
    const expiraTexto = formatShortDate(anuncio.expiraEm);
    const exclusaoTexto = formatShortDate(anuncio.exclusaoPrevistaEm);

    if (anuncio.status === "EXPIRADO") {
        const diasExcl = Number(anuncio.diasParaExclusao ?? 0);
        modalValidityStrip.classList.add("is-expired");
        modalValidityStrip.textContent = `🚨 Anúncio expirado! Será apagado automaticamente em ${diasExcl} dia(s) (${exclusaoTexto}). Estenda para 60 dias com o Plano Premium.`;
    } else if (anuncio.status === "VENDIDO") {
        modalValidityStrip.textContent = `Lote marcado como vendido · exclusão automática prevista após ${exclusaoTexto}.`;
    } else if (anuncio.emAvisoExpiracao) {
        const dias = Number(anuncio.diasRestantes ?? 0);
        modalValidityStrip.classList.add("is-warning");
        modalValidityStrip.textContent = `⚠ Expira em ${dias} dia(s) (${expiraTexto}). Se não renovar, será apagado em ${exclusaoTexto}.`;
    } else if (anuncio.planoAnuncio === "PREMIUM") {
        modalValidityStrip.classList.add("is-premium");
        modalValidityStrip.textContent = `★ Plano Premium · ${anuncio.diasRestantes} dia(s) restante(s) (válido até ${expiraTexto}).`;
    } else {
        modalValidityStrip.textContent = `⏳ Plano Básico (${anuncio.duracaoDias || 15} dias) · ${anuncio.diasRestantes} dia(s) restante(s) até ${expiraTexto}.`;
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
    renderModalValidity(anuncio);
    const priceHidden = Boolean(anuncio.precoOculto || anuncio.preco === null || anuncio.preco === undefined);
    if (modalPricing && modalPricingLocked) {
        modalPricing.hidden = priceHidden;
        modalPricingLocked.hidden = !priceHidden;
    }
    if (!priceHidden) {
        modalPrice.textContent = priceFormatter.format(anuncio.preco);
        modalUnit.textContent = `por ${anuncio.unidade}`;

        const totalLote = Number(anuncio.preco) * Number(anuncio.quantidade);
        modalTotal.textContent = Number.isFinite(totalLote) ? priceFormatter.format(totalLote) : "Sob consulta";
    }

    modalDescription.textContent = anuncio.descricao;
    if (modalMetal) modalMetal.textContent = anuncio.tipoMetal || "Não informado";
    if (modalCondition) modalCondition.textContent = anuncio.condicao || "Não informada";
    if (modalDelivery) modalDelivery.textContent = anuncio.modalidadeEntrega || "A combinar";
    modalLocation.textContent = `${anuncio.cidade} - ${anuncio.estado}`;
    modalQuantity.textContent = `${anuncio.quantidade} ${anuncio.unidade}`;
    modalSeller.textContent = anuncio.vendedorTipoConta
        ? `${anuncio.vendedor} (${anuncio.vendedorTipoConta})`
        : anuncio.vendedor;
    modalCopyLink.textContent = "Copiar link";

    renderModalStatus(anuncio);

    if (modalManage) modalManage.open = false;
    if (manageFeedback) {
        manageFeedback.textContent = "";
        delete manageFeedback.dataset.state;
    }
    if (manageOwnerNote && manageCodeLabel) {
        const ehDono = Boolean(anuncio.pertenceAoUsuario);
        manageOwnerNote.hidden = !ehDono;
        manageCodeLabel.hidden = ehDono;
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
    const unlockBtn = event.target.closest("[data-unlock-price]");
    if (unlockBtn) {
        const card = unlockBtn.closest(".listing-card");
        openAuthModal("register", card ? card.dataset.anuncioId : null);
        return;
    }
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
        const ehDono = Boolean(currentModalAnuncio.pertenceAoUsuario);
        const codigo = manageCodeInput?.value?.trim() || "";
        if (!ehDono && !codigo) {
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
            if (codigo) saveManagementCodeLocally(atualizado.id, codigo);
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
        const ehDono = Boolean(currentModalAnuncio.pertenceAoUsuario);
        const codigo = manageCodeInput?.value?.trim() || "";
        if (!ehDono && !codigo) {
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
            const headers = codigo ? { "X-Codigo-Gerenciamento": codigo } : {};
            const response = await fetch(apiUrl(`/api/anuncios/${currentModalAnuncio.id}`), {
                method: "DELETE",
                headers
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
            if (managementExpiryInfo && created.expiraEm) {
                managementExpiryInfo.textContent = `Válido até ${formatShortDate(created.expiraEm)} (${created.duracaoDias || 15} dias). Se vencer sem renovação, será excluído em ${formatShortDate(created.exclusaoPrevistaEm)}.`;
            }
            managementCodeBox.hidden = false;
        }

        resetAllFilters();
        await loadListings();
        await refreshMyListingsStatus();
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

function formatCpf(digits) {
    return digits
        .replace(/^(\d{3})(\d)/, "$1.$2")
        .replace(/^(\d{3})\.(\d{3})(\d)/, "$1.$2.$3")
        .replace(/\.(\d{3})(\d)/, ".$1-$2");
}

function formatCnpj(digits) {
    return digits
        .replace(/^(\d{2})(\d)/, "$1.$2")
        .replace(/^(\d{2})\.(\d{3})(\d)/, "$1.$2.$3")
        .replace(/\.(\d{3})(\d)/, ".$1/$2")
        .replace(/(\d{4})(\d)/, "$1-$2");
}

function formatDocumentValue(raw, perfil) {
    const digits = String(raw || "").replace(/\D/g, "").slice(0, perfil === "CPF" ? 11 : 14);
    if (perfil === "CPF") return formatCpf(digits);
    if (perfil === "MEI" && digits.length <= 11) return formatCpf(digits);
    return formatCnpj(digits);
}

function syncRegisterAccountType(tipoConta) {
    accountTypeCards.forEach((card) => {
        const isSelected = card.dataset.accountType === tipoConta;
        card.classList.toggle("selected", isSelected);
        const radio = card.querySelector('input[type="radio"]');
        if (radio) radio.checked = isSelected;
    });

    if (registerPerfilSelect) {
        const options = ACCOUNT_PROFILE_OPTIONS[tipoConta] || ACCOUNT_PROFILE_OPTIONS.EMPRESA;
        registerPerfilSelect.innerHTML = options
            .map((opt) => `<option value="${opt.value}">${opt.label}</option>`)
            .join("");
    }
    syncRegisterDocumentLabels();
}

function syncRegisterDocumentLabels() {
    const perfil = registerPerfilSelect?.value || "CNPJ_ME";
    if (perfil === "CPF") {
        if (registerDocumentLabel) registerDocumentLabel.textContent = "CPF";
        if (registerDocumentoInput) {
            registerDocumentoInput.placeholder = "000.000.000-00";
            registerDocumentoInput.maxLength = 14;
            registerDocumentoInput.value = formatDocumentValue(registerDocumentoInput.value, "CPF");
        }
        if (registerNameLabel) registerNameLabel.textContent = "Nome completo";
        if (registerNomeInput) registerNomeInput.placeholder = "Ex.: João Pedro Silva";
    } else if (perfil === "MEI") {
        if (registerDocumentLabel) registerDocumentLabel.textContent = "CNPJ do MEI ou CPF";
        if (registerDocumentoInput) {
            registerDocumentoInput.placeholder = "00.000.000/0001-00 ou CPF";
            registerDocumentoInput.maxLength = 18;
            registerDocumentoInput.value = formatDocumentValue(registerDocumentoInput.value, "MEI");
        }
        if (registerNameLabel) registerNameLabel.textContent = "Nome completo ou nome fantasia MEI";
        if (registerNomeInput) registerNomeInput.placeholder = "Ex.: João Silva Serralheria MEI";
    } else {
        if (registerDocumentLabel) registerDocumentLabel.textContent = "CNPJ";
        if (registerDocumentoInput) {
            registerDocumentoInput.placeholder = "00.000.000/0000-00";
            registerDocumentoInput.maxLength = 18;
            registerDocumentoInput.value = formatDocumentValue(registerDocumentoInput.value, perfil);
        }
        if (registerNameLabel) registerNameLabel.textContent = "Razão social ou nome da empresa";
        if (registerNomeInput) registerNomeInput.placeholder = "Ex.: Metalúrgica Horizonte Ltda";
    }
}

function switchAuthTab(tab) {
    const isRegister = tab === "register";
    if (authTabLogin) authTabLogin.setAttribute("aria-selected", String(!isRegister));
    if (authTabRegister) authTabRegister.setAttribute("aria-selected", String(isRegister));
    if (loginForm) loginForm.hidden = isRegister;
    if (registerForm) registerForm.hidden = !isRegister;
    if (loginFeedback) {
        loginFeedback.textContent = "";
        delete loginFeedback.dataset.state;
    }
    if (registerFeedback) {
        registerFeedback.textContent = "";
        delete registerFeedback.dataset.state;
    }
}

function openAuthModal(tab = "login", anuncioIdToRefresh = null) {
    if (!authModal) return;
    pendingUnlockAnuncioId = anuncioIdToRefresh;
    switchAuthTab(tab);
    if (!authModal.open) {
        authModal.showModal();
    }
    if (tab === "register") {
        registerDocumentoInput?.focus();
    } else {
        document.querySelector("#login-email")?.focus();
    }
}

function closeAuthModal() {
    if (authModal?.open) {
        authModal.close();
    }
}

function prefillListingFormFromUser(user) {
    if (!user || !listingForm) return;
    const vendedorInput = listingForm.querySelector('input[name="vendedor"]');
    const whatsappInput = listingForm.querySelector('input[name="whatsapp"]');
    const cidadeInput = listingForm.querySelector('input[name="cidade"]');
    const estadoSelect = listingForm.querySelector('select[name="estado"]');

    if (vendedorInput && !vendedorInput.value.trim()) vendedorInput.value = user.nome || "";
    if (whatsappInput && !whatsappInput.value.trim() && user.whatsapp) whatsappInput.value = user.whatsapp;
    if (cidadeInput && !cidadeInput.value.trim() && user.cidade) cidadeInput.value = user.cidade;
    if (estadoSelect && !estadoSelect.value && user.estado) estadoSelect.value = user.estado;
}

function updateAuthUi() {
    const autenticado = Boolean(currentUser);
    if (authGuestActions) authGuestActions.hidden = autenticado;
    if (authUserActions) authUserActions.hidden = !autenticado;
    if (priceGateBanner) priceGateBanner.hidden = autenticado;

    if (autenticado) {
        if (userPillBadge) userPillBadge.textContent = currentUser.perfilRotulo || currentUser.tipoConta;
        if (userPillName) userPillName.textContent = currentUser.nome;
        prefillListingFormFromUser(currentUser);
    } else if (expirationAlertBanner) {
        expirationAlertBanner.hidden = true;
    }

    if (openPremiumBtn) {
        const isPremium = Boolean(currentUser?.premiumAtivo);
        openPremiumBtn.classList.toggle("is-active", isPremium);
        openPremiumBtn.textContent = isPremium ? "★ Premium ativo" : "★ Planos";
    }

    if (formValidityNote) {
        if (currentUser?.premiumAtivo) {
            formValidityNote.textContent = `★ Plano Premium ativo: seus novos anúncios duram ${plansConfig.diasPremium} dias.`;
        } else {
            formValidityNote.textContent = `Validade padrão de ${plansConfig.diasBasico} dias (Plano Premium dura ${plansConfig.diasPremium} dias). Você será avisado antes da exclusão.`;
        }
    }

    if (sortFilter) {
        const menorPrecoOpt = sortFilter.querySelector('option[value="menor_preco"]');
        const maiorPrecoOpt = sortFilter.querySelector('option[value="maior_preco"]');
        if (menorPrecoOpt) {
            menorPrecoOpt.disabled = !autenticado;
            menorPrecoOpt.textContent = autenticado ? "Menor preço" : "Menor preço (requer login)";
        }
        if (maiorPrecoOpt) {
            maiorPrecoOpt.disabled = !autenticado;
            maiorPrecoOpt.textContent = autenticado ? "Maior preço" : "Maior preço (requer login)";
        }
        if (!autenticado && (sortFilter.value === "menor_preco" || sortFilter.value === "maior_preco")) {
            sortFilter.value = "recentes";
        }
    }
}

async function refreshOpenModalIfNeeded(targetId = null) {
    const idToLoad = targetId || currentModalAnuncio?.id;
    if (!idToLoad) return;
    try {
        const response = await fetch(apiUrl(`/api/anuncios/${encodeURIComponent(idToLoad)}`));
        if (!response.ok) return;
        const atualizado = await response.json();
        anunciosById.set(String(atualizado.id), atualizado);
        if (currentModalAnuncio && String(currentModalAnuncio.id) === String(atualizado.id)) {
            openListingModal(atualizado);
        } else if (targetId) {
            openListingModal(atualizado);
        }
    } catch {
        // Ignora silenciosamente
    }
}

async function handleAuthSuccess(authData) {
    currentUser = authData.usuario || null;
    updateAuthUi();
    closeAuthModal();
    const targetId = pendingUnlockAnuncioId;
    pendingUnlockAnuncioId = null;
    await loadListings();
    await refreshMyListingsStatus();
    await refreshOpenModalIfNeeded(targetId);
}

async function fetchPlansConfig() {
    try {
        const response = await fetch(apiUrl("/api/planos"));
        if (!response.ok) return;
        const data = await response.json();
        plansConfig = { ...plansConfig, ...data };
        if (planBasicDays) planBasicDays.textContent = `${plansConfig.diasBasico} dias ativo no mural`;
        if (planBasicWarn) planBasicWarn.textContent = `Aviso ${plansConfig.diasAvisoPrevio} dias antes de vencer`;
        if (planBasicGrace) planBasicGrace.textContent = `${plansConfig.diasCarenciaExclusao} dias de aviso antes de apagar`;
        if (planPremiumDays) planPremiumDays.textContent = `${plansConfig.diasPremium} dias por anúncio (4× mais tempo)`;
        if (planPremiumPrice) {
            const precoNum = Number(plansConfig.precoPremiumMensal);
            const precoFmt = Number.isFinite(precoNum) ? priceFormatter.format(precoNum) : `R$ ${plansConfig.precoPremiumMensal}`;
            planPremiumPrice.innerHTML = `${escapeHtml(precoFmt)}<small>/mês</small>`;
        }
        updateAuthUi();
    } catch {
        // Mantém padrões locais
    }
}

async function refreshMyListingsStatus() {
    if (!currentUser) {
        myListingsCache = null;
        if (myListingsAlertBadge) myListingsAlertBadge.hidden = true;
        if (expirationAlertBanner) expirationAlertBanner.hidden = true;
        return;
    }
    try {
        const response = await fetch(apiUrl("/api/anuncios/meus"));
        if (!response.ok) return;
        const data = await response.json();
        myListingsCache = data;
        const totalAlertas = (data.expiradosCount || 0) + (data.expirandoEmBreveCount || 0);

        if (myListingsAlertBadge) {
            myListingsAlertBadge.textContent = String(totalAlertas);
            myListingsAlertBadge.hidden = totalAlertas === 0;
        }
        if (expirationAlertBanner) {
            expirationAlertBanner.hidden = totalAlertas === 0;
            if (totalAlertas > 0) {
                if (expirationAlertTitle) {
                    expirationAlertTitle.textContent = data.expiradosCount > 0
                        ? `Atenção: ${data.expiradosCount} anúncio(s) expirado(s) aguardando exclusão!`
                        : `Aviso: ${data.expirandoEmBreveCount} anúncio(s) perto do vencimento`;
                }
                if (expirationAlertText) {
                    expirationAlertText.textContent = data.expiradosCount > 0
                        ? "Anúncios expirados saem do mural e são apagados automaticamente após o período de carência. Renove com o Plano Premium para manter no ar por +60 dias."
                        : "Seus anúncios estão próximos da data limite. Após expirar, entram em aviso de exclusão automática.";
                }
            }
        }
        if (myListingsModal?.open) {
            renderMyListingsModal(data);
        }
    } catch {
        // Ignora falha silenciosa de atualização de alertas
    }
}

function renderMyListingsModal(data) {
    if (!myListingsSummary || !myListingsList) return;
    const itens = data?.itens || [];
    myListingsSummary.innerHTML = `
        <span class="summary-pill">Total: ${data?.totalItens || 0}</span>
        <span class="summary-pill">Ativos: ${data?.ativosCount || 0}</span>
        <span class="summary-pill is-warn">Expirando: ${data?.expirandoEmBreveCount || 0}</span>
        <span class="summary-pill is-danger">Expirados p/ apagar: ${data?.expiradosCount || 0}</span>
    `;

    if (!itens.length) {
        myListingsList.innerHTML = '<div class="empty-state"><strong>Você ainda não publicou anúncios com esta conta.</strong>Use o formulário abaixo para publicar seu primeiro lote.</div>';
        return;
    }

    myListingsList.innerHTML = itens.map((item) => {
        const isExpired = item.status === "EXPIRADO";
        const isSold = item.status === "VENDIDO";
        const statusCls = isExpired ? "is-expired" : (isSold ? "is-sold" : "");
        const statusLabel = isExpired ? "Expirado · Apagando" : item.status;
        const expiraTexto = formatShortDate(item.expiraEm);
        const exclusaoTexto = formatShortDate(item.exclusaoPrevistaEm);
        let warningHtml = "";
        if (isExpired) {
            warningHtml = `<p class="my-listing-warning">🚨 Prazo encerrado em ${expiraTexto}. Será apagado automaticamente em ${item.diasParaExclusao} dia(s) (${exclusaoTexto}).</p>`;
        } else if (item.emAvisoExpiracao && item.status === "ATIVO") {
            warningHtml = `<p class="my-listing-warning">⚠ Faltam ${item.diasRestantes} dia(s) para vencer (${expiraTexto}). Exclusão automática prevista em ${exclusaoTexto}.</p>`;
        }

        const canExtend = item.status !== "VENDIDO";
        return `
            <article class="my-listing-item ${isExpired ? "is-expired" : ""}" data-my-anuncio-id="${item.id}">
                <div class="my-listing-top">
                    <div>
                        <h3>${escapeHtml(item.titulo)} ${item.planoAnuncio === "PREMIUM" ? "★" : ""}</h3>
                        <div class="my-listing-meta">${escapeHtml(item.categoria)} · ${escapeHtml(item.cidade)} - ${escapeHtml(item.estado)} · Expira em ${escapeHtml(expiraTexto)}</div>
                    </div>
                    <span class="my-listing-status ${statusCls}">${escapeHtml(statusLabel)}</span>
                </div>
                ${warningHtml}
                <div class="my-listing-actions">
                    <button class="button button-outline" type="button" data-my-action="open" data-id="${item.id}">Abrir detalhes</button>
                    ${canExtend ? `<button class="button button-accent" type="button" data-my-action="extend" data-id="${item.id}">Estender +${plansConfig.diasPremium}d (Premium)</button>` : ""}
                    <button class="button button-danger-outline" type="button" data-my-action="delete" data-id="${item.id}">Excluir</button>
                </div>
            </article>
        `;
    }).join("");
}

async function openMyListingsModal() {
    if (!myListingsModal) return;
    if (!currentUser) {
        openAuthModal("login");
        return;
    }
    if (!myListingsModal.open) {
        myListingsModal.showModal();
    }
    await refreshMyListingsStatus();
    if (myListingsCache) {
        renderMyListingsModal(myListingsCache);
    }
}

function openPremiumModal() {
    if (!premiumModal) return;
    if (premiumFeedback) {
        premiumFeedback.textContent = "";
        delete premiumFeedback.dataset.state;
    }
    if (premiumModalSubtitle) {
        premiumModalSubtitle.textContent = currentUser?.premiumAtivo
            ? "Seu Plano Premium já está ativo! Você pode publicar por 60 dias e renovar seus anúncios."
            : "Assine o Plano Premium para estender seus anúncios para 60 dias e evitar que sejam apagados.";
    }
    if (subscribePremiumBtn) {
        subscribePremiumBtn.disabled = false;
        subscribePremiumBtn.textContent = currentUser?.premiumAtivo
            ? "Plano Premium já ativo ✓"
            : "Assinar Plano Premium ↗";
    }
    if (!premiumModal.open) {
        premiumModal.showModal();
    }
}

async function tryExtendListingToPremium(anuncioId) {
    if (!currentUser) {
        openAuthModal("login", anuncioId);
        return;
    }
    if (!currentUser.premiumAtivo) {
        openPremiumModal();
        if (premiumFeedback) {
            premiumFeedback.textContent = "Para estender um anúncio por +60 dias, é necessário ter o Plano Premium ativo.";
            premiumFeedback.dataset.state = "error";
        }
        return;
    }
    try {
        const response = await fetch(apiUrl(`/api/anuncios/${anuncioId}/renovar`), { method: "POST" });
        const data = await response.json().catch(() => null);
        if (!response.ok) {
            if (response.status === 402) {
                openPremiumModal();
                return;
            }
            throw new Error(data?.message || "Não foi possível renovar o anúncio.");
        }
        if (currentModalAnuncio && String(currentModalAnuncio.id) === String(anuncioId)) {
            openListingModal(data);
        }
        await loadListings();
        await refreshMyListingsStatus();
        if (manageFeedback && listingModal?.open) {
            manageFeedback.textContent = `Anúncio estendido para ${plansConfig.diasPremium} dias (Plano Premium)!`;
            manageFeedback.dataset.state = "success";
        }
    } catch (error) {
        if (manageFeedback && listingModal?.open) {
            manageFeedback.textContent = error.message;
            manageFeedback.dataset.state = "error";
        } else {
            window.alert(error.message);
        }
    }
}

async function fetchCurrentUser() {
    try {
        const response = await fetch(apiUrl("/api/auth/me"));
        if (!response.ok) {
            currentUser = null;
        } else {
            const data = await response.json();
            currentUser = data?.autenticado ? data.usuario : null;
        }
    } catch {
        currentUser = null;
    }
    updateAuthUi();
}

if (openLoginBtn) openLoginBtn.addEventListener("click", () => openAuthModal("login"));
if (openRegisterBtn) openRegisterBtn.addEventListener("click", () => openAuthModal("register"));
if (bannerLoginBtn) bannerLoginBtn.addEventListener("click", () => openAuthModal("login"));
if (bannerRegisterBtn) bannerRegisterBtn.addEventListener("click", () => openAuthModal("register"));
if (modalUnlockPriceBtn) {
    modalUnlockPriceBtn.addEventListener("click", () => {
        openAuthModal("register", currentModalAnuncio?.id || null);
    });
}
if (authModalClose) authModalClose.addEventListener("click", closeAuthModal);
if (authModal) {
    authModal.addEventListener("click", (event) => {
        if (event.target === authModal) closeAuthModal();
    });
}
if (authTabLogin) authTabLogin.addEventListener("click", () => switchAuthTab("login"));
if (authTabRegister) authTabRegister.addEventListener("click", () => switchAuthTab("register"));
if (switchToRegisterBtn) switchToRegisterBtn.addEventListener("click", () => switchAuthTab("register"));
if (switchToLoginBtn) switchToLoginBtn.addEventListener("click", () => switchAuthTab("login"));

accountTypeCards.forEach((card) => {
    card.addEventListener("click", () => {
        syncRegisterAccountType(card.dataset.accountType);
    });
});
if (registerPerfilSelect) {
    registerPerfilSelect.addEventListener("change", syncRegisterDocumentLabels);
}
if (registerDocumentoInput) {
    registerDocumentoInput.addEventListener("input", () => {
        const perfil = registerPerfilSelect?.value || "CNPJ_ME";
        registerDocumentoInput.value = formatDocumentValue(registerDocumentoInput.value, perfil);
    });
}

if (loginForm) {
    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const formData = new FormData(loginForm);
        const payload = {
            email: String(formData.get("email") || "").trim(),
            senha: String(formData.get("senha") || "")
        };
        if (loginSubmitBtn) loginSubmitBtn.disabled = true;
        loginFeedback.textContent = "Verificando credenciais...";
        delete loginFeedback.dataset.state;

        try {
            const response = await fetch(apiUrl("/api/auth/login"), {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
            const data = await response.json().catch(() => null);
            if (!response.ok) {
                const firstFieldError = data?.errors ? Object.values(data.errors)[0] : null;
                throw new Error(firstFieldError || data?.message || "Não foi possível entrar.");
            }
            loginForm.reset();
            await handleAuthSuccess(data);
        } catch (error) {
            loginFeedback.textContent = error.message;
            loginFeedback.dataset.state = "error";
        } finally {
            if (loginSubmitBtn) loginSubmitBtn.disabled = false;
        }
    });
}

if (registerForm) {
    registerForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const formData = new FormData(registerForm);
        const payload = {
            tipoConta: String(formData.get("tipoConta") || "EMPRESA"),
            perfilDocumento: String(formData.get("perfilDocumento") || "CNPJ_ME"),
            documento: String(formData.get("documento") || "").trim(),
            nome: String(formData.get("nome") || "").trim(),
            email: String(formData.get("email") || "").trim(),
            whatsapp: String(formData.get("whatsapp") || "").trim(),
            cidade: String(formData.get("cidade") || "").trim(),
            estado: String(formData.get("estado") || "").trim().toUpperCase(),
            senha: String(formData.get("senha") || "")
        };
        if (registerSubmitBtn) registerSubmitBtn.disabled = true;
        registerFeedback.textContent = "Criando sua conta...";
        delete registerFeedback.dataset.state;

        try {
            const response = await fetch(apiUrl("/api/auth/cadastro"), {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
            const data = await response.json().catch(() => null);
            if (!response.ok) {
                const firstFieldError = data?.errors ? Object.values(data.errors)[0] : null;
                throw new Error(firstFieldError || data?.message || "Não foi possível criar a conta.");
            }
            registerForm.reset();
            syncRegisterAccountType("EMPRESA");
            await handleAuthSuccess(data);
        } catch (error) {
            registerFeedback.textContent = error.message;
            registerFeedback.dataset.state = "error";
        } finally {
            if (registerSubmitBtn) registerSubmitBtn.disabled = false;
        }
    });
}

if (logoutBtn) {
    logoutBtn.addEventListener("click", async () => {
        logoutBtn.disabled = true;
        try {
            await fetch(apiUrl("/api/auth/logout"), { method: "POST" });
        } finally {
            currentUser = null;
            updateAuthUi();
            logoutBtn.disabled = false;
            await loadListings();
            await refreshMyListingsStatus();
            await refreshOpenModalIfNeeded();
        }
    });
}

if (manageExtendPremiumBtn) {
    manageExtendPremiumBtn.addEventListener("click", () => {
        if (!currentModalAnuncio) return;
        tryExtendListingToPremium(currentModalAnuncio.id);
    });
}

if (openMyListingsBtn) openMyListingsBtn.addEventListener("click", openMyListingsModal);
if (alertOpenMyListingsBtn) alertOpenMyListingsBtn.addEventListener("click", openMyListingsModal);
if (myListingsClose) myListingsClose.addEventListener("click", () => myListingsModal?.close());
if (myListingsModal) {
    myListingsModal.addEventListener("click", (event) => {
        if (event.target === myListingsModal) myListingsModal.close();
    });
}
if (myListingsList) {
    myListingsList.addEventListener("click", async (event) => {
        const btn = event.target.closest("[data-my-action]");
        if (!btn) return;
        const action = btn.dataset.myAction;
        const id = btn.dataset.id;
        if (action === "open") {
            const item = (myListingsCache?.itens || []).find((i) => String(i.id) === String(id));
            if (item) {
                myListingsModal?.close();
                openListingModal(item);
            }
        } else if (action === "extend") {
            await tryExtendListingToPremium(id);
        } else if (action === "delete") {
            if (!window.confirm("Excluir este anúncio permanentemente?")) return;
            const resp = await fetch(apiUrl(`/api/anuncios/${id}`), { method: "DELETE" });
            if (resp.ok) {
                await loadListings();
                await refreshMyListingsStatus();
            }
        }
    });
}

if (openPremiumBtn) openPremiumBtn.addEventListener("click", openPremiumModal);
if (alertOpenPremiumBtn) alertOpenPremiumBtn.addEventListener("click", openPremiumModal);
if (premiumModalClose) premiumModalClose.addEventListener("click", () => premiumModal?.close());
if (premiumModal) {
    premiumModal.addEventListener("click", (event) => {
        if (event.target === premiumModal) premiumModal.close();
    });
}
if (subscribePremiumBtn) {
    subscribePremiumBtn.addEventListener("click", () => {
        if (!currentUser) {
            premiumModal?.close();
            openAuthModal("register");
            return;
        }
        if (currentUser.premiumAtivo) {
            if (premiumFeedback) {
                premiumFeedback.textContent = "Sua conta já está com o Plano Premium ativo.";
                premiumFeedback.dataset.state = "success";
            }
            return;
        }
        if (plansConfig.checkoutConfigurado && plansConfig.checkoutUrl) {
            window.open(plansConfig.checkoutUrl, "_blank", "noopener,noreferrer");
            return;
        }
        if (premiumFeedback) {
            premiumFeedback.textContent = "Para receber pagamentos reais da assinatura Premium, conecte o provedor Stripe (METALNEXO_STRIPE_CHECKOUT_URL) nas configurações do projeto.";
            premiumFeedback.dataset.state = "error";
        }
    });
}

syncRegisterAccountType("EMPRESA");
fetchPlansConfig();
fetchCurrentUser().then(async () => {
    await loadListings();
    await refreshMyListingsStatus();
    await openAnuncioFromUrlIfPresent();
});
