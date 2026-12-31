
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    const searchInput = document.getElementById("workerSearch");
    const searchButton = document.getElementById("searchWorkersBtn");
    const suggestionsBox = document.getElementById("searchSuggestions");
    const categoryFilter = document.getElementById("categoryFilter");
    const workersContainer = document.getElementById("workersContainer");
    const loading = document.getElementById("workersLoading");
    const message = document.getElementById("workersMessage");
    const workerCount = document.getElementById("workerCount");

    let categories = [];
    let allWorkers = [];
    let selectedCategoryId = "";

    // ---------- HELPERS ----------

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[char]);
    }

    function showMessage(text) {
        message.textContent = text;
        message.classList.remove("hidden");
    }

    function hideMessage() {
        message.textContent = "";
        message.classList.add("hidden");
    }

    function getCategoryByName(name) {
        return categories.find(category =>
            category.name.toLowerCase() === name.toLowerCase()
        );
    }

    // ---------- LOAD CATEGORIES ----------

    async function loadCategories() {

        const response = await RepairFlow.apiRequest(
            RepairFlowConfig.API.CATEGORIES,
            { method: "GET" }
        );

        categories = Array.isArray(response) ? response : [];

        categoryFilter.innerHTML =
            '<option value="">All Services</option>';

        categories.forEach(category => {

            const option = document.createElement("option");

            option.value = category.id;
            option.textContent = category.name;

            categoryFilter.appendChild(option);
        });
    }

    // ---------- RENDER WORKERS ----------

    function renderWorkers(workers) {

        workersContainer.innerHTML = "";
        hideMessage();

        workerCount.textContent = `${workers.length} found`;

        if (workers.length === 0) {
            showMessage("No professionals found for this service.");
            return;
        }

        workers.forEach(worker => {

            const name = worker.fullName || "Professional";

            const location = [
                worker.district,
                worker.state
            ].filter(Boolean).join(", ") || "Location not specified";

            const card = document.createElement("article");

            card.className = "worker-result-card";

            card.innerHTML = `
                <div class="flex-between">
                    <span class="badge badge-orange">
                        ${escapeHTML(selectedCategoryName())}
                    </span>
                    <span class="text-muted">★ New</span>
                </div>

                <div class="worker-avatar" aria-hidden="true">
                    ${escapeHTML(name.charAt(0).toUpperCase())}
                </div>

                <h3>${escapeHTML(name)}</h3>

                <p>📍 ${escapeHTML(location)}</p>

                <p>
                    Experience:
                    ${escapeHTML(worker.experienceYears ?? 0)} years
                </p>

                <p>
                    Starting from ₹${escapeHTML(worker.startingPrice ?? "N/A")}
                </p>

                <p>${escapeHTML(worker.bio || "Professional service provider")}</p>

                <div class="worker-card-actions">
                    <span class="text-muted">Service professional</span>

                    <a class="btn btn-primary btn-small"
                       href="worker-details.html?workerCode=${encodeURIComponent(worker.workerCode)}">
                       View Profile
                    </a>
                </div>
            `;

            workersContainer.appendChild(card);
        });
    }

    function selectedCategoryName() {

        const category = categories.find(item =>
            String(item.id) === String(selectedCategoryId)
        );

        return category?.name || "Home Services";
    }

    // ---------- SEARCH WORKERS ----------

    async function searchWorkers(categoryId) {

        if (!categoryId) {
            allWorkers = [];
            renderWorkers([]);
            showMessage("Please select a service to find professionals.");
            return;
        }

        loading.classList.remove("hidden");
        workersContainer.innerHTML = "";
        hideMessage();

        try {

            const response = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.WORKER_SEARCH}?categoryId=${encodeURIComponent(categoryId)}`,
                { method: "GET" }
            );

            allWorkers = Array.isArray(response) ? response : [];

            renderWorkers(allWorkers);

        } catch (error) {

            showMessage(error.message || "Unable to load professionals.");

            workerCount.textContent = "Unavailable";

        } finally {

            loading.classList.add("hidden");
        }
    }

    // ---------- SUGGESTIONS ----------

    function renderSuggestions() {

        const query = searchInput.value.trim().toLowerCase();

        suggestionsBox.innerHTML = "";

        if (!query) {
            suggestionsBox.classList.add("hidden");
            return;
        }

        const matches = categories.filter(category =>
            category.name.toLowerCase().includes(query)
        ).slice(0, 6);

        if (matches.length === 0) {
            suggestionsBox.classList.add("hidden");
            return;
        }

        matches.forEach(category => {

            const item = document.createElement("button");

            item.type = "button";
            item.className = "search-suggestion";
            item.textContent = category.name;

            item.addEventListener("click", () => {

                searchInput.value = category.name;

                selectedCategoryId = category.id;
                categoryFilter.value = category.id;

                suggestionsBox.classList.add("hidden");

                searchWorkers(category.id);
            });

            suggestionsBox.appendChild(item);
        });

        suggestionsBox.classList.remove("hidden");
    }

    // ---------- SEARCH INPUT ----------

    searchInput.addEventListener("input", () => {

        selectedCategoryId = "";
        categoryFilter.value = "";

        renderSuggestions();
    });

    searchInput.addEventListener("keydown", event => {

        if (event.key === "Enter") {

            event.preventDefault();

            suggestionsBox.classList.add("hidden");

            const query = searchInput.value.trim().toLowerCase();

            const category = categories.find(item =>
                item.name.toLowerCase() === query
            );

            if (category) {
                selectedCategoryId = category.id;
                categoryFilter.value = category.id;
                searchWorkers(category.id);
            } else {
                showMessage("Please select a valid service category.");
            }
        }

        if (event.key === "Escape") {
            suggestionsBox.classList.add("hidden");
        }
    });

    searchButton.addEventListener("click", () => {

        suggestionsBox.classList.add("hidden");

        const query = searchInput.value.trim().toLowerCase();

        const category = categories.find(item =>
            item.name.toLowerCase() === query
        );

        if (category) {
            selectedCategoryId = category.id;
            categoryFilter.value = category.id;
            searchWorkers(category.id);
        } else {
            showMessage("Please select a valid service category.");
        }
    });

    // ---------- CATEGORY DROPDOWN ----------

    categoryFilter.addEventListener("change", () => {

        selectedCategoryId = categoryFilter.value;

        const category = categories.find(item =>
            String(item.id) === String(selectedCategoryId)
        );

        searchInput.value = category?.name || "";

        searchWorkers(selectedCategoryId);

        document.querySelectorAll("[data-category]").forEach(chip => {

            chip.classList.toggle(
                "active",
                chip.dataset.category.toLowerCase() ===
                (category?.name || "").toLowerCase()
            );
        });
    });

    // ---------- CATEGORY CHIPS ----------

    document.querySelectorAll("[data-category]").forEach(chip => {

        chip.addEventListener("click", () => {

            const categoryName = chip.dataset.category;

            document.querySelectorAll("[data-category]").forEach(item => {
                item.classList.toggle("active", item === chip);
            });

            if (!categoryName) {

                selectedCategoryId = "";
                categoryFilter.value = "";
                searchInput.value = "";

                allWorkers = [];
                workersContainer.innerHTML = "";
                workerCount.textContent = "0 found";

                showMessage("Please select a service to find professionals.");

                return;
            }

            const category = getCategoryByName(categoryName);

            if (!category) {
                showMessage("This service category is not available.");
                return;
            }

            selectedCategoryId = category.id;
            categoryFilter.value = category.id;
            searchInput.value = category.name;

            searchWorkers(category.id);
        });
    });

    // ---------- CLOSE SUGGESTIONS ----------

    document.addEventListener("click", event => {

        if (!event.target.closest(".workers-search-wrap")) {
            suggestionsBox.classList.add("hidden");
        }
    });

    // ---------- INITIALIZE ----------

    try {

        await loadCategories();

        const urlCategory = new URLSearchParams(
            window.location.search
        ).get("category");

        if (urlCategory) {

            const category = categories.find(item =>
                item.name.toLowerCase() === urlCategory.toLowerCase()
            );

            if (category) {

                selectedCategoryId = category.id;
                categoryFilter.value = category.id;
                searchInput.value = category.name;

                await searchWorkers(category.id);
            }
        }

    } catch (error) {

        showMessage(error.message || "Unable to initialize professional search.");

        workerCount.textContent = "Unavailable";
    }

});
