
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    const workerCode = new URLSearchParams(
        window.location.search
    ).get("workerCode");

    const loading = document.getElementById("profileLoading");
    const profile = document.getElementById("workerProfile");
    const profileMessage = document.getElementById("profileMessage");
    const bookingForm = document.getElementById("bookingForm");

    let currentWorker = null;
    let currentOffering = null;

    function showProfileError(message) {
        profileMessage.textContent = message;
        profileMessage.classList.remove("hidden");
    }

    function setText(id, value) {
        const element = document.getElementById(id);
        if (element) element.textContent = value;
    }

    function displayWorker(worker, offerings = []) {

        currentWorker = worker;

        currentOffering =
            offerings.find(item => item.active) || null;

        const name = worker.fullName || "Professional";
        const category = currentOffering?.categoryName || "Home Services";

        const location = [worker.district, worker.state]
            .filter(Boolean)
            .join(", ");

        setText("profileAvatar", name.charAt(0).toUpperCase());
        setText("profileName", name);
        setText("profileCategory", category);

        setText(
            "profileLocation",
            "📍 " + (location || "Location not specified")
        );

        setText(
            "profileExperience",
            `${worker.experienceYears ?? 0} years of experience`
        );

        setText("profileRating", "New");

        setText(
            "profilePrice",
            currentOffering?.startingPrice != null
                ? `₹${currentOffering.startingPrice}`
                : "Contact"
        );

        setText(
            "profileAvailability",
            worker.available ? "Available" : "Unavailable"
        );

        setText(
            "profileDescription",
            worker.bio || "Contact this professional to discuss your requirements."
        );

        document.title = `${name} | RepairFlow`;

        profile.classList.remove("hidden");
    }

    async function loadProfile() {

        if (!workerCode) {
            showProfileError(
                "Professional code is missing. Please select a professional from the search page."
            );
            loading.classList.add("hidden");
            return;
        }

        try {

            const workerResponse = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.WORKERS}/${encodeURIComponent(workerCode)}`,
                { method: "GET" }
            );

            const worker = workerResponse.data || workerResponse;

            const offeringResponse = await RepairFlow.apiRequest(
                `${RepairFlowConfig.API.WORKERS}/${encodeURIComponent(workerCode)}/offerings`,
                { method: "GET" }
            );

            const offerings = offeringResponse.data || offeringResponse;

            displayWorker(worker, offerings);

        } catch (error) {

            showProfileError(
                error.message || "Unable to load this professional's profile."
            );

        } finally {
            loading.classList.add("hidden");
        }
    }

    // ---------- BOOKING FORM ----------

    bookingForm.addEventListener("submit", async event => {

        event.preventDefault();

        const message = document.getElementById("bookingMessage");
        const button = document.getElementById("bookingButton");

        if (!RepairFlow.isLoggedIn()) {

            window.location.href =
                `login.html?redirect=${encodeURIComponent(
                    `worker-details.html?workerCode=${workerCode}`
                )}`;

            return;
        }

        if (RepairFlow.getRole() !== "CUSTOMER") {
            message.textContent =
                "Only customer accounts can request a booking.";
            message.className = "auth-message alert-error";
            return;
        }

        if (!currentWorker) {
            message.textContent = "Worker profile is not loaded.";
            message.className = "auth-message alert-error";
            return;
        }

        if (!currentOffering || !currentOffering.id) {
            message.textContent =
                "This professional currently has no active service offering.";
            message.className = "auth-message alert-error";
            return;
        }

        const user = RepairFlow.getUser();
        const customerId = Number(user?.userId ?? user?.id);

        if (!Number.isInteger(customerId) || customerId <= 0) {
            message.textContent =
                "Customer ID is missing from your login session. Please log out and sign in again.";
            message.className = "auth-message alert-error";
            return;
        }

        const bookingDate =
            document.getElementById("bookingDate").value;

        const bookingTime =
            document.getElementById("bookingTime").value;

        const description =
            document.getElementById("bookingDescription").value.trim();

        if (!bookingDate || !bookingTime || !description) {
            message.textContent =
                "Please enter the booking date, time and description.";
            message.className = "auth-message alert-error";
            return;
        }

        // LocalDateTime format: yyyy-MM-ddTHH:mm:ss
        const scheduledAt = `${bookingDate}T${bookingTime}:00`;

        const selectedDateTime = new Date(scheduledAt);

        if (
            Number.isNaN(selectedDateTime.getTime()) ||
            selectedDateTime <= new Date()
        ) {
            message.textContent =
                "Please select a future date and time.";
            message.className = "auth-message alert-error";
            return;
        }

        const payload = {
            workerCode: currentWorker.workerCode || workerCode,
            customerId: customerId,
            offeringId: Number(currentOffering.id),
            description: description,
            scheduledAt: scheduledAt
        };

        button.disabled = true;
        button.textContent = "Sending request...";
        message.textContent = "";

        try {

            const response = await RepairFlow.apiRequest(
                RepairFlowConfig.API.BOOKINGS,
                {
                    method: "POST",
                    body: JSON.stringify(payload)
                }
            );

            message.textContent =
                `Booking request sent successfully! Booking code: ${response.bookingCode || "Created"}`;

            message.className = "auth-message alert-success";

            bookingForm.reset();

        } catch (error) {

            message.textContent =
                error.message || "Unable to send booking request.";

            message.className = "auth-message alert-error";

        } finally {

            button.disabled = false;
            button.textContent = "Send Booking Request →";
        }
    });

    // ---------- MINIMUM BOOKING DATE ----------

    const dateInput = document.getElementById("bookingDate");

    const now = new Date();

    const localToday = [
        now.getFullYear(),
        String(now.getMonth() + 1).padStart(2, "0"),
        String(now.getDate()).padStart(2, "0")
    ].join("-");

    dateInput.min = localToday;

    await loadProfile();
});
