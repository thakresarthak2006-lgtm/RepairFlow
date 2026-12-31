
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    // 1. Check login and worker role
    if (!RepairFlow.requireRole("WORKER")) {
        return;
    }

    // 2. Get HTML elements
    const fields = {
        form: document.getElementById("offeringForm"),
        list: document.getElementById("offeringsList"),
        loading: document.getElementById("offeringsLoading"),
        message: document.getElementById("offeringsMessage"),
        formMessage: document.getElementById("offeringFormMessage"),

        id: document.getElementById("offeringId"),
        category: document.getElementById("offeringCategory"),
        name: document.getElementById("offeringName"),
        description: document.getElementById("offeringDescription"),
        price: document.getElementById("offeringPrice"),

        saveButton: document.getElementById("saveOfferingButton"),
        cancelButton: document.getElementById("cancelOfferingEdit"),
        formTitle: document.getElementById("offeringFormTitle")
    };

    let workerCode = null;
    let allOfferings = [];
    let allCategories = [];

    // 3. API helper
    async function apiRequest(url, options = {}) {
        const token = RepairFlow.getToken();

        const response = await fetch(url, {
            ...options,
            headers: {
                "Content-Type": "application/json",
                ...(token ? { "Authorization": `Bearer ${token}` } : {}),
                ...(options.headers || {})
            }
        });

        const text = await response.text();

        let data = null;

        try {
            data = text ? JSON.parse(text) : null;
        } catch {
            data = text;
        }

        if (!response.ok) {
            const errorMessage =
                typeof data === "string"
                    ? data
                    : data?.message || data?.error || `Request failed (${response.status})`;

            throw new Error(errorMessage);
        }

        return data;
    }

    // 4. Display messages
    function showFormMessage(message, type = "error") {
        fields.formMessage.textContent = message;
        fields.formMessage.className =
            `auth-message ${type === "success" ? "success" : "error"}`;
    }

    function clearFormMessage() {
        fields.formMessage.textContent = "";
        fields.formMessage.className = "auth-message";
    }

    function showListMessage(message) {
        fields.message.textContent = message;
        fields.message.classList.remove("hidden");
    }

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, character => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[character]);
    }

    // 5. Get logged-in worker profile
    async function loadWorkerProfile() {
        const profile = await apiRequest("/api/workers/me");

        if (!profile || !profile.workerCode) {
            throw new Error("Worker profile or worker code not found.");
        }

        workerCode = profile.workerCode;
    }

    // 6. Load categories from database
    async function loadCategories() {
        const categories = await apiRequest("/api/categories");

        if (!Array.isArray(categories)) {
            throw new Error("Invalid category response from server.");
        }

        allCategories = categories.filter(category => category.active !== false);

        fields.category.innerHTML =
            '<option value="">Select category</option>';

        allCategories.forEach(category => {
            const option = document.createElement("option");

            option.value = category.id;
            option.textContent = category.name;

            fields.category.appendChild(option);
        });
    }

    // 7. Load worker offerings
    async function loadOfferings() {
        fields.loading.classList.remove("hidden");
        fields.list.innerHTML = "";
        fields.message.classList.add("hidden");

        try {
            const data = await apiRequest(
                `/api/workers/${encodeURIComponent(workerCode)}/offerings`
            );

            if (Array.isArray(data)) {
                allOfferings = data;
            } else if (Array.isArray(data?.offerings)) {
                allOfferings = data.offerings;
            } else if (Array.isArray(data?.data)) {
                allOfferings = data.data;
            } else {
                allOfferings = [];
            }

            renderOfferings();

        } catch (error) {
            showListMessage(error.message || "Unable to load your services.");
        } finally {
            fields.loading.classList.add("hidden");
        }
    }

    // 8. Render offerings
    function renderOfferings() {
        fields.list.innerHTML = "";

        if (allOfferings.length === 0) {
            fields.list.innerHTML = `
                <div class="empty-state">
                    <h3>No services added yet</h3>
                    <p>Add your first service using the form.</p>
                </div>
            `;
            return;
        }

        allOfferings.forEach(offering => {
            const categoryName =
                offering.categoryName ||
                offering.category?.name ||
                offering.name ||
                "Service";

            const price =
                offering.startingPrice ??
                offering.price ??
                0;

            const active = offering.active !== false;

            const card = document.createElement("div");
            card.className = "offering-card";

            card.innerHTML = `
                <div class="offering-card-header">
                    <div>
                        <h3>${escapeHTML(categoryName)}</h3>
                        <span class="badge ${active ? "badge-success" : "badge-secondary"}">
                            ${active ? "Active" : "Inactive"}
                        </span>
                    </div>

                    <strong>₹${escapeHTML(price)}</strong>
                </div>

                <div class="offering-card-actions">
                    <button
                        type="button"
                        class="btn btn-secondary btn-small"
                        data-action="edit">
                        Edit Price
                    </button>

                    <button
                        type="button"
                        class="btn btn-secondary btn-small"
                        data-action="toggle">
                        ${active ? "Deactivate" : "Activate"}
                    </button>
                </div>
            `;

            card.querySelector('[data-action="edit"]')
                .addEventListener("click", () => editOffering(offering));

            card.querySelector('[data-action="toggle"]')
                .addEventListener("click", () => toggleOffering(offering));

            fields.list.appendChild(card);
        });
    }

    // 9. Add or edit an offering
    fields.form.addEventListener("submit", async event => {
        event.preventDefault();
        clearFormMessage();

        const categoryId = Number(fields.category.value);
        const startingPrice = Number(fields.price.value);
        const offeringId = fields.id.value;

        if (!offeringId && !categoryId) {
            showFormMessage("Please select a service category.");
            return;
        }

        if (!Number.isFinite(startingPrice) || startingPrice < 1) {
            showFormMessage("Please enter a valid starting price.");
            return;
        }

        const isEditing = Boolean(offeringId);

        const url = isEditing
            ? `/api/workers/${encodeURIComponent(workerCode)}/offerings/${encodeURIComponent(offeringId)}`
            : `/api/workers/${encodeURIComponent(workerCode)}/offerings`;

        const payload = isEditing
            ? { startingPrice }
            : { categoryId, startingPrice };

        fields.saveButton.disabled = true;
        fields.saveButton.textContent = isEditing ? "Updating..." : "Saving...";

        try {
            await apiRequest(url, {
                method: isEditing ? "PUT" : "POST",
                body: JSON.stringify(payload)
            });

            showFormMessage(
                isEditing
                    ? "Service price updated successfully!"
                    : "Service added successfully!",
                "success"
            );

            resetForm();
            await loadOfferings();

        } catch (error) {
            showFormMessage(error.message || "Unable to save service.");
        } finally {
            fields.saveButton.disabled = false;
            fields.saveButton.textContent = "Save Service";
        }
    });

    // 10. Edit an existing offering
    function editOffering(offering) {
        const offeringId = offering.id ?? offering.offeringId;

        if (!offeringId) {
            showFormMessage("Offering ID is missing.");
            return;
        }

        fields.id.value = offeringId;

        const categoryId =
            offering.categoryId ??
            offering.category?.id;

        if (categoryId != null) {
            fields.category.value = String(categoryId);
        }

        fields.price.value =
            offering.startingPrice ??
            offering.price ??
            "";

        fields.name.value =
            offering.categoryName ||
            offering.category?.name ||
            offering.name ||
            "";

        fields.description.value = offering.description || "";

        fields.formTitle.textContent = "Edit service price";
        fields.saveButton.textContent = "Update Price";
        fields.cancelButton.classList.remove("hidden");

        clearFormMessage();

        fields.form.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }

    // 11. Activate or deactivate offering
    async function toggleOffering(offering) {
        const offeringId = offering.id ?? offering.offeringId;

        if (!offeringId) {
            showListMessage("Offering ID is missing.");
            return;
        }

        const newStatus = offering.active === false;

        try {
            await apiRequest(
                `/api/workers/${encodeURIComponent(workerCode)}/offerings/${encodeURIComponent(offeringId)}/status`,
                {
                    method: "PATCH",
                    body: JSON.stringify({
                        active: newStatus
                    })
                }
            );

            await loadOfferings();

        } catch (error) {
            showListMessage(error.message || "Unable to update service status.");
        }
    }

    // 12. Reset form
    function resetForm() {
        fields.form.reset();
        fields.id.value = "";

        fields.formTitle.textContent = "Add a service";
        fields.saveButton.textContent = "Save Service";

        fields.cancelButton.classList.add("hidden");

        clearFormMessage();
    }

    fields.cancelButton.addEventListener("click", resetForm);

    // 13. Initialize page
    try {
        await loadWorkerProfile();
        await loadCategories();
        await loadOfferings();

    } catch (error) {
        fields.loading.classList.add("hidden");
        showListMessage(error.message || "Unable to initialize My Services page.");
    }

});
