
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    const user = RepairFlow.getUser();

    if (!RepairFlow.isLoggedIn()) {
        window.location.href = "login.html?redirect=customer-dashboard.html";
        return;
    }

    if (RepairFlow.getRole() !== "CUSTOMER") {
        window.location.href = RepairFlow.getDashboardUrl();
        return;
    }

    const customerId = user?.userId;

    const loading = document.getElementById("customerDashboardLoading");
    const bookingsContainer = document.getElementById("customerBookings");
    const message = document.getElementById("customerDashboardMessage");

    document.getElementById("customerName").textContent =
        user?.fullName || "Customer";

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
        const normalized = String(status || "").toUpperCase();

        if (["ACCEPTED", "IN_PROGRESS", "COMPLETED"].includes(normalized)) {
            return "badge-green";
        }

        if (["REJECTED", "CANCELLED"].includes(normalized)) {
            return "badge-red";
        }

        return "badge-yellow";
    }

    function updateStats(stats) {

        document.getElementById("totalBookings").textContent =
            stats.totalBookings ?? 0;

        document.getElementById("pendingBookings").textContent =
            stats.pendingBookings ?? 0;

        document.getElementById("acceptedBookings").textContent =
            stats.acceptedBookings ?? 0;

        document.getElementById("completedBookings").textContent =
            stats.completedBookings ?? 0;
    }

    function renderBookings(bookings) {

        bookingsContainer.innerHTML = "";

        if (!Array.isArray(bookings) || bookings.length === 0) {
            bookingsContainer.innerHTML = `
                <div class="empty-state">
                    <div style="font-size:38px">📅</div>
                    <h3>No bookings yet</h3>
                    <p>You haven't requested any home services yet.</p>
                    <a href="workers.html" class="btn btn-primary">
                        Find a Professional
                    </a>
                </div>
            `;
            return;
        }

        bookings.forEach(booking => {

            const workerName = booking.workerName || "Professional";
            const service = booking.serviceName || "Home Service";

            const date = booking.scheduledAt
                ? new Date(booking.scheduledAt).toLocaleString()
                : "Not specified";

            const status = booking.status || "PENDING";

            const card = document.createElement("article");
            card.className = "booking-card";

            card.innerHTML = `
                <div class="booking-card-header">
                    <div>
                        <h3>${escapeHTML(service)}</h3>
                        <p>Professional: ${escapeHTML(workerName)}</p>
                        <p>Booking ID: ${escapeHTML(booking.bookingCode)}</p>
                    </div>

                    <span class="badge ${statusClass(status)}">
                        ${escapeHTML(status)}
                    </span>
                </div>

                <div class="booking-information">
                    <span>📅 ${escapeHTML(date)}</span>
                    <span>💰 ₹${escapeHTML(booking.finalPrice ?? "0")}</span>
                </div>

                <p class="text-muted">
                    ${escapeHTML(booking.description || "No additional details.")}
                </p>
            `;

            bookingsContainer.appendChild(card);
        });
    }

    async function loadDashboard() {

        loading.classList.remove("hidden");
        message.classList.add("hidden");

        try {

            if (!customerId) {
                throw new Error("Customer ID not found. Please login again.");
            }

            const [stats, bookings] = await Promise.all([

                RepairFlow.apiRequest(
                    `${RepairFlowConfig.API.CUSTOMER_DASHBOARD}/${customerId}/dashboard`,
                    { method: "GET" }
                ),

                RepairFlow.apiRequest(
                    `${RepairFlowConfig.API.CUSTOMER_BOOKINGS}/${customerId}`,
                    { method: "GET" }
                )

            ]);

            updateStats(stats);
            renderBookings(bookings);

        } catch (error) {

            message.textContent =
                error.message || "Unable to load your dashboard.";

            message.classList.remove("hidden");
            message.classList.add("alert-error");

            bookingsContainer.innerHTML = `
                <div class="empty-state">
                    <h3>Unable to load bookings</h3>
                    <p>Please refresh the page and try again.</p>

                    <button class="btn btn-secondary" id="retryDashboard">
                        Try Again
                    </button>
                </div>
            `;

            document.getElementById("retryDashboard")
                ?.addEventListener("click", loadDashboard);

        } finally {
            loading.classList.add("hidden");
        }
    }

    await loadDashboard();
});
