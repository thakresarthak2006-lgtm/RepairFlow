
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    if (!RepairFlow.isLoggedIn()) {
        window.location.href = "login.html?redirect=worker-bookings.html";
        return;
    }

    if (RepairFlow.getRole() !== "WORKER") {
        window.location.href = RepairFlow.getDashboardUrl();
        return;
    }

    const list = document.getElementById("workerBookingsList");
    const loading = document.getElementById("workerBookingsLoading");
    const message = document.getElementById("workerBookingsMessage");

    let allBookings = [];
    let activeStatus = "ALL";
    let currentWorkerCode = null;

    function escapeHTML(value) {
        return String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#039;"
        })[char]);
    }

    function statusClass(status) {
        const value = String(status || "").toUpperCase();

        if (["ACCEPTED", "COMPLETED"].includes(value)) {
            return "badge-green";
        }

        if (["REJECTED", "CANCELLED"].includes(value)) {
            return "badge-red";
        }

        return "badge-yellow";
    }

    function formatDate(dateValue) {
        if (!dateValue) return "Date not specified";

        const date = new Date(dateValue);

        if (Number.isNaN(date.getTime())) {
            return escapeHTML(dateValue);
        }

        return date.toLocaleString("en-IN", {
            dateStyle: "medium",
            timeStyle: "short"
        });
    }

    function renderBookings() {

        list.innerHTML = "";
        message.classList.add("hidden");

        const filtered = activeStatus === "ALL"
            ? allBookings
            : allBookings.filter(booking =>
                String(booking.status || "").toUpperCase() === activeStatus
            );

        if (filtered.length === 0) {
            list.innerHTML = `
                <div class="empty-state">
                    <div style="font-size:36px">📋</div>
                    <h3>No bookings found</h3>
                    <p>There are no requests in this category.</p>
                </div>
            `;
            return;
        }

        filtered.forEach(booking => {

            const bookingCode = booking.bookingCode;
            const status = String(booking.status || "PENDING").toUpperCase();

            const customer = booking.customerName || "Customer";
            const service = booking.serviceName || "Home Service";

            let actionButtons = "";

            if (status === "PENDING") {
                actionButtons = `
                    <div class="booking-actions">
                        <button class="btn btn-primary btn-small"
                            data-booking-action="ACCEPT"
                            data-booking-id="${escapeHTML(bookingCode)}">
                            Accept
                        </button>

                        <button class="btn btn-danger btn-small"
                            data-booking-action="REJECT"
                            data-booking-id="${escapeHTML(bookingCode)}">
                            Reject
                        </button>
                    </div>
                `;
            } else if (status === "ACCEPTED") {
                actionButtons = `
                    <div class="booking-actions">
                        <button class="btn btn-primary btn-small"
                            data-booking-action="START"
                            data-booking-id="${escapeHTML(bookingCode)}">
                            Start Work
                        </button>
                    </div>
                `;
            } else if (status === "IN_PROGRESS") {
                actionButtons = `
                    <div class="booking-actions">
                        <button class="btn btn-primary btn-small"
                            data-booking-action="COMPLETE"
                            data-booking-id="${escapeHTML(bookingCode)}">
                            Mark Completed
                        </button>
                    </div>
                `;
            }

            const card = document.createElement("article");
            card.className = "booking-card";

            card.innerHTML = `
                <div class="booking-card-header">
                    <div>
                        <h3>${escapeHTML(service)}</h3>
                        <p>Customer: ${escapeHTML(customer)}</p>
                        <small>Booking: ${escapeHTML(bookingCode)}</small>
                    </div>

                    <span class="badge ${statusClass(status)}">
                        ${escapeHTML(status)}
                    </span>
                </div>

                <div class="booking-information">
                    <span>📅 ${formatDate(booking.scheduledAt)}</span>
                    <span>💰 ₹${escapeHTML(booking.finalPrice ?? "Not specified")}</span>
                </div>

                <p class="text-muted">
                    ${escapeHTML(booking.description || "No additional details provided.")}
                </p>

                ${actionButtons}
            `;

            list.appendChild(card);
        });
    }

    async function loadBookings() {

        loading.classList.remove("hidden");
        message.classList.add("hidden");

        try {

            // 1. Get the logged-in worker's profile
            const worker = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.WORKERS}/me`,
                { method: "GET" }
            );

            currentWorkerCode = worker.workerCode;

            if (!currentWorkerCode) {
                throw new Error("Worker code not found in profile.");
            }

            // 2. Fetch bookings using the actual worker code
            const response = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.BOOKINGS}/worker/${encodeURIComponent(currentWorkerCode)}`,
                { method: "GET" }
            );

            allBookings = Array.isArray(response) ? response : [];

            renderBookings();

        } catch (error) {

            console.error("Worker bookings error:", error);

            message.textContent =
                error.message || "Unable to load booking requests.";

            message.classList.remove("hidden");
            message.classList.add("alert-error");

        } finally {
            loading.classList.add("hidden");
        }
    }

    async function updateBookingStatus(bookingCode, action, button) {

        if (!bookingCode || !currentWorkerCode) {
            message.textContent = "Booking code or worker code is missing.";
            message.classList.remove("hidden");
            return;
        }

        const statusMap = {
            ACCEPT: "ACCEPTED",
            REJECT: "REJECTED",
            START: "IN_PROGRESS",
            COMPLETE: "COMPLETED"
        };

        const newStatus = statusMap[action];

        if (!newStatus) return;

        if (!window.confirm(`Are you sure you want to change this booking to ${newStatus}?`)) {
            return;
        }

        button.disabled = true;
        button.textContent = "Updating...";

        try {

            await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.BOOKINGS}/${encodeURIComponent(bookingCode)}/worker/${encodeURIComponent(currentWorkerCode)}/status`,
                {
                    method: "PATCH",
                    body: JSON.stringify({
                        status: newStatus
                    })
                }
            );

            await loadBookings();

        } catch (error) {

            message.textContent =
                error.message || "Unable to update booking status.";

            message.classList.remove("hidden");
            message.classList.add("alert-error");

            button.disabled = false;
            button.textContent = "Try Again";
        }
    }

    document.querySelectorAll("[data-status]").forEach(tab => {

        tab.addEventListener("click", () => {

            activeStatus = tab.dataset.status;

            document.querySelectorAll("[data-status]").forEach(item => {
                item.classList.toggle("active", item === tab);
            });

            renderBookings();
        });
    });

    list.addEventListener("click", event => {

        const button = event.target.closest("[data-booking-action]");

        if (!button) return;

        updateBookingStatus(
            button.dataset.bookingId,
            button.dataset.bookingAction,
            button
        );
    });

    await loadBookings();
});
