
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    if (!RepairFlow.isLoggedIn()) {
        window.location.href = "login.html?redirect=worker-dashboard.html";
        return;
    }

    if (RepairFlow.getRole() !== "WORKER") {
        window.location.href = RepairFlow.getDashboardUrl();
        return;
    }

    const loading = document.getElementById("workerDashboardLoading");
    const bookingsContainer = document.getElementById("recentWorkerBookings");
    const message = document.getElementById("workerDashboardMessage");

    const user = RepairFlow.getUser();

    document.getElementById("workerName").textContent =
        user?.fullName || user?.name || "Professional";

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

        if (["ACCEPTED", "CONFIRMED", "COMPLETED"].includes(value)) {
            return "badge-green";
        }

        if (["REJECTED", "CANCELLED"].includes(value)) {
            return "badge-red";
        }

        return "badge-yellow";
    }

    function normalizeBookings(response) {
        if (Array.isArray(response)) return response;
        if (Array.isArray(response?.bookings)) return response.bookings;
        if (Array.isArray(response?.data)) return response.data;
        if (Array.isArray(response?.content)) return response.content;

        return [];
    }

    function updateStats(stats) {
        document.getElementById("totalWorkerBookings").textContent =
            stats.totalBookings ?? 0;

        document.getElementById("pendingWorkerBookings").textContent =
            stats.pendingBookings ?? 0;

        document.getElementById("acceptedWorkerBookings").textContent =
            stats.acceptedBookings ?? 0;

        document.getElementById("completedWorkerBookings").textContent =
            stats.completedBookings ?? 0;
    }

    function formatDate(dateValue) {
        if (!dateValue) return "Date not specified";

        const date = new Date(dateValue);

        if (Number.isNaN(date.getTime())) {
            return dateValue;
        }

        return date.toLocaleString("en-IN", {
            dateStyle: "medium",
            timeStyle: "short"
        });
    }

    function renderRecentBookings(bookings) {
        bookingsContainer.innerHTML = "";

        if (bookings.length === 0) {
            bookingsContainer.innerHTML = `
                <div class="empty-state">
                    <div style="font-size:36px">📋</div>
                    <h3>No booking requests yet</h3>
                    <p>New customer requests will appear here.</p>
                </div>
            `;
            return;
        }

        bookings.slice(0, 5).forEach(booking => {

            const customer = booking.customerName || "Customer";
            const service = booking.serviceName || "Home Service";
            const status = booking.status || "PENDING";

            const card = document.createElement("article");
            card.className = "booking-card";

            card.innerHTML = `
                <div class="booking-card-header">
                    <div>
                        <h3>${escapeHTML(service)}</h3>
                        <p>Customer: ${escapeHTML(customer)}</p>
                        <p>Booking ID: ${escapeHTML(booking.bookingCode || "-")}</p>
                    </div>

                    <span class="badge ${statusClass(status)}">
                        ${escapeHTML(status)}
                    </span>
                </div>

                <div class="booking-information">
                    <span>📅 ${escapeHTML(formatDate(booking.scheduledAt))}</span>
                    <span>💰 ₹${escapeHTML(booking.finalPrice ?? 0)}</span>
                </div>

                <p>${escapeHTML(booking.description || "")}</p>
            `;

            bookingsContainer.appendChild(card);
        });
    }

    async function loadDashboard() {

        loading.classList.remove("hidden");
        message.classList.add("hidden");
        bookingsContainer.innerHTML = "";

        try {

            // STEP 1: Get logged-in worker profile
            const profile = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.WORKERS}/me`,
                { method: "GET" }
            );

            const workerCode = profile.workerCode;

            if (!workerCode) {
                throw new Error("Worker code not found in profile.");
            }

            document.getElementById("workerName").textContent =
                profile.fullName || user?.fullName || "Professional";

            // STEP 2: Get dashboard statistics
            // STEP 3: Get recent bookings
            const [statsResult, bookingsResult] = await Promise.allSettled([

                RepairFlow.apiRequest(
                    `${RepairFlowConfig.API.WORKERS}/${encodeURIComponent(workerCode)}/dashboard`,
                    { method: "GET" }
                ),

                RepairFlow.apiRequest(
                    `${RepairFlowConfig.API.BOOKINGS}/worker/${encodeURIComponent(workerCode)}`,
                    { method: "GET" }
                )

            ]);

            if (statsResult.status === "fulfilled") {
                updateStats(statsResult.value);
            } else {
                throw statsResult.reason;
            }

            if (bookingsResult.status === "fulfilled") {
                const bookings = normalizeBookings(bookingsResult.value);
                renderRecentBookings(bookings);
            } else {
                throw bookingsResult.reason;
            }

        } catch (error) {

            console.error("Worker dashboard error:", error);

            message.textContent =
                error.message || "Unable to load worker dashboard.";

            message.classList.remove("hidden");
            message.classList.add("alert-error");

            bookingsContainer.innerHTML = `
                <div class="empty-state">
                    <h3>Dashboard data unavailable</h3>
                    <p>Please try again.</p>
                    <button class="btn btn-secondary" id="retryWorkerDashboard">
                        Try Again
                    </button>
                </div>
            `;

            document.getElementById("retryWorkerDashboard")
                ?.addEventListener("click", loadDashboard);

        } finally {
            loading.classList.add("hidden");
        }
    }

    await loadDashboard();
});
