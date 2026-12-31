
"use strict";

document.addEventListener("DOMContentLoaded", async () => {

    const form = document.getElementById("availabilityForm");
    const loading = document.getElementById("availabilityLoading");
    const availabilityToggle = document.getElementById("availabilityToggle");
    const availabilityRows = document.getElementById("availabilityRows");
    const statusText = document.getElementById("availabilityStatusText");
    const message = document.getElementById("availabilityMessage");
    const saveButton = document.getElementById("saveAvailabilityButton");

    if (!form) return;

    if (!RepairFlow.requireRole("WORKER")) return;

    const DAYS = [
        "MONDAY",
        "TUESDAY",
        "WEDNESDAY",
        "THURSDAY",
        "FRIDAY",
        "SATURDAY",
        "SUNDAY"
    ];

    let workerCode = null;

    // Get the logged-in worker's profile first.
    async function loadWorkerProfile() {
        const profile = await RepairFlow.apiRequest("/api/workers/me");

        if (!profile || !profile.workerCode) {
            throw new Error("Worker profile or worker code not found.");
        }

        workerCode = profile.workerCode;
    }

    // Correct availability endpoint.
    function getAvailabilityUrl() {
        if (!workerCode) {
            throw new Error("Worker profile is not loaded.");
        }

        return `/api/workers/${encodeURIComponent(workerCode)}/availability`;
    }

    function showMessage(text, type) {
        message.textContent = text;
        message.className = `availability-message alert alert-${type}`;
        message.classList.remove("hidden");
    }

    function hideMessage() {
        message.textContent = "";
        message.classList.add("hidden");
    }

    function updateStatusText() {
        if (availabilityToggle.checked) {
            statusText.textContent =
                "You are currently accepting booking requests.";
            statusText.classList.remove("status-disabled");
        } else {
            statusText.textContent =
                "You are currently not accepting new booking requests.";
            statusText.classList.add("status-disabled");
        }
    }

    function updateDayInputs(row) {
        const enabled = row.querySelector(".day-enabled").checked;
        const start = row.querySelector(".day-start");
        const end = row.querySelector(".day-end");

        start.disabled = !enabled;
        end.disabled = !enabled;

        row.classList.toggle("day-disabled", !enabled);
    }

    function setDefaultSchedule() {
        const rows =
            availabilityRows.querySelectorAll(".availability-day-row");

        rows.forEach(row => updateDayInputs(row));
    }

    function renderSchedule(schedule) {
        const rows =
            availabilityRows.querySelectorAll(".availability-day-row");

        rows.forEach(row => {
            const day = row.dataset.day;

            const savedDay = schedule.find(item =>
                String(item.day || item.dayOfWeek || "").toUpperCase() === day
            );

            if (!savedDay) {
                updateDayInputs(row);
                return;
            }

            const enabledInput = row.querySelector(".day-enabled");
            const startInput = row.querySelector(".day-start");
            const endInput = row.querySelector(".day-end");

            enabledInput.checked =
                savedDay.enabled === true || savedDay.available === true;

            if (savedDay.startTime) {
                startInput.value = String(savedDay.startTime).substring(0, 5);
            }

            if (savedDay.endTime) {
                endInput.value = String(savedDay.endTime).substring(0, 5);
            }

            updateDayInputs(row);
        });
    }

    async function loadAvailability() {
        try {
            const response = await RepairFlow.apiRequest(
                getAvailabilityUrl()
            );

            if (response && typeof response.available === "boolean") {
                availabilityToggle.checked = response.available;
            }

            const schedule = Array.isArray(response?.schedule)
                ? response.schedule
                : [];

            renderSchedule(schedule);
            updateStatusText();

        } catch (error) {
            console.error("Availability loading error:", error);

            showMessage(
                error.message ||
                "Could not load saved availability.",
                "error"
            );

            setDefaultSchedule();
            updateStatusText();

        } finally {
            loading.classList.add("hidden");
            form.classList.remove("hidden");
        }
    }

    function collectSchedule() {
        const rows =
            availabilityRows.querySelectorAll(".availability-day-row");

        const schedule = [];

        for (const row of rows) {
            const day = row.dataset.day;
            const enabled = row.querySelector(".day-enabled").checked;
            const startTime = row.querySelector(".day-start").value;
            const endTime = row.querySelector(".day-end").value;

            if (enabled) {
                if (!startTime || !endTime) {
                    throw new Error(
                        `Please select both times for ${day}.`
                    );
                }

                if (startTime >= endTime) {
                    throw new Error(
                        `End time must be later than start time for ${day}.`
                    );
                }
            }

            schedule.push({
                day,
                enabled,
                startTime: enabled ? startTime : null,
                endTime: enabled ? endTime : null
            });
        }

        return schedule;
    }

    availabilityToggle.addEventListener("change", updateStatusText);

    availabilityRows
        .querySelectorAll(".availability-day-row")
        .forEach(row => {
            row.querySelector(".day-enabled")
                .addEventListener("change", () => {
                    updateDayInputs(row);
                });
        });

    form.addEventListener("submit", async event => {
        event.preventDefault();
        hideMessage();

        let schedule;

        try {
            schedule = collectSchedule();
        } catch (error) {
            showMessage(error.message, "error");
            return;
        }

        const payload = {
            available: availabilityToggle.checked,
            schedule
        };

        saveButton.disabled = true;
        saveButton.textContent = "Saving...";

        try {
            const response = await RepairFlow.apiRequest(
                getAvailabilityUrl(),
                {
                    method: "PUT",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify(payload)
                }
            );

            showMessage(
                typeof response === "string"
                    ? response
                    : "Your availability has been saved successfully.",
                "success"
            );

        } catch (error) {
            console.error("Availability save error:", error);

            showMessage(
                error.message ||
                "Unable to save availability. Please try again.",
                "error"
            );

        } finally {
            saveButton.disabled = false;
            saveButton.textContent = "Save Availability";
        }
    });

    // Initialisation
    setDefaultSchedule();

    try {
        await loadWorkerProfile();
        await loadAvailability();

    } catch (error) {
        console.error("Worker initialisation error:", error);

        showMessage(
            error.message || "Unable to load worker profile.",
            "error"
        );

        loading.classList.add("hidden");
        form.classList.remove("hidden");
    }
});
