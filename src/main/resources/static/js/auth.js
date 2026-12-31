
/* =========================================================
   REPAIRFLOW — LOGIN AND REGISTRATION
========================================================= */

"use strict";

document.addEventListener("DOMContentLoaded", () => {

    const loginForm = document.getElementById("loginForm");
    const registerForm = document.getElementById("registerForm");

    // ---------- MESSAGE HELPER ----------

    function showMessage(element, message, type = "error") {
        if (!element) return;

        element.textContent = message;

        if (!message) {
            element.className = "auth-message";
            return;
        }

        element.className =
            `auth-message ${type === "success" ? "alert-success" : "alert-error"}`;
    }

    function setLoading(button, loading, originalText) {
        if (!button) return;

        button.disabled = loading;
        button.textContent = loading ? "Please wait..." : originalText;
    }

    // ---------- REDIRECT AFTER LOGIN ----------

    function redirectAfterLogin(role) {
        const params = new URLSearchParams(window.location.search);
        const requestedPage = params.get("redirect");

        const allowedPages = [
            "index.html",
            "workers.html",
            "customer-dashboard.html",
            "worker-dashboard.html"
        ];

        if (requestedPage && allowedPages.includes(requestedPage)) {
            window.location.href = requestedPage;
            return;
        }

        window.location.href = RepairFlow.getDashboardUrl(role);
    }

    // ---------- LOGIN ----------

    if (loginForm) {
        loginForm.addEventListener("submit", async event => {
            event.preventDefault();

            const message = document.getElementById("loginMessage");
            const button = document.getElementById("loginButton");

            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;

            const rememberElement = document.getElementById("rememberMe");
            const remember = rememberElement ? rememberElement.checked : false;

            if (!email || !password) {
                showMessage(message, "Please enter your email and password.");
                return;
            }

            setLoading(button, true, "Sign In →");
            showMessage(message, "");

            try {
                const response = await RepairFlow.apiRequest(
                    RepairFlowConfig.API.AUTH.LOGIN,
                    {
                        method: "POST",
                        body: JSON.stringify({ email, password })
                    }
                );

                const token =
                    response.token ||
                    response.accessToken ||
                    response.jwt;

                const user =
                    response.user ||
                    response.userDetails ||
                    response;

                const role = String(user.role || "").toUpperCase();

                if (!token) {
                    throw new Error(
                        "Login response did not contain an authentication token."
                    );
                }

                if (!["CUSTOMER", "WORKER", "ADMIN"].includes(role)) {
                    throw new Error("Your account role was not returned correctly.");
                }

                RepairFlow.saveSession(token, user, remember);

                showMessage(message, "Login successful. Redirecting...", "success");

                setTimeout(() => redirectAfterLogin(role), 500);

            } catch (error) {
                showMessage(message, error.message || "Unable to sign in.");
                setLoading(button, false, "Sign In →");
            }
        });
    }

    // ---------- REGISTRATION ----------

    if (registerForm) {

        const workerFields = document.getElementById("workerFields");

        const experienceInput = document.getElementById("experienceYears");
        const stateInput = document.getElementById("state");
        const districtInput = document.getElementById("district");

        const roleInputs = registerForm.querySelectorAll('input[name="role"]');

        // Show/hide worker fields based on selected role.
        function updateRegistrationFields() {

            const selectedRole = registerForm.querySelector(
                'input[name="role"]:checked'
            );

            const isWorker = selectedRole && selectedRole.value === "WORKER";

            workerFields.hidden = !isWorker;

            experienceInput.required = isWorker;
            stateInput.required = isWorker;
            districtInput.required = isWorker;
        }

        roleInputs.forEach(input => {
            input.addEventListener("change", updateRegistrationFields);
        });

        // Support URLs such as register.html?role=WORKER
        const roleFromUrl = new URLSearchParams(
            window.location.search
        ).get("role");

        if (roleFromUrl === "WORKER" || roleFromUrl === "CUSTOMER") {
            const roleInput = registerForm.querySelector(
                `input[name="role"][value="${roleFromUrl}"]`
            );

            if (roleInput) {
                roleInput.checked = true;
            }
        }

        updateRegistrationFields();

        registerForm.addEventListener("submit", async event => {
            event.preventDefault();

            const message = document.getElementById("registerMessage");
            const button = document.getElementById("registerButton");

            const roleInput = registerForm.querySelector(
                'input[name="role"]:checked'
            );

            const fullName = document.getElementById("fullName").value.trim();
            const mobileNumber = document.getElementById("mobileNumber").value.trim();
            const email = document.getElementById("registerEmail").value.trim();
            const password = document.getElementById("registerPassword").value;

            if (!roleInput) {
                showMessage(message, "Please select Customer or Worker.");
                return;
            }

            if (!fullName || !mobileNumber || !email || !password) {
                showMessage(message, "Please complete all required fields.");
                return;
            }

            if (!/^[0-9]{10}$/.test(mobileNumber)) {
                showMessage(message, "Enter a valid 10-digit mobile number.");
                return;
            }

            if (password.length < 8) {
                showMessage(message, "Password must contain at least 8 characters.");
                return;
            }

            const role = roleInput.value;

            // Common fields for both account types.
            const requestData = {
                fullName,
                mobileNumber,
                email,
                password
            };

            let registerEndpoint;

            // Worker-specific fields and endpoint.
            if (role === "WORKER") {

                const experienceYears = Number(experienceInput.value);
                const state = stateInput.value.trim();
                const district = districtInput.value.trim();
                const bio = document.getElementById("bio").value.trim();

                if (
                    experienceInput.value === "" ||
                    !Number.isInteger(experienceYears) ||
                    experienceYears < 0
                ) {
                    showMessage(message, "Please enter valid experience in years.");
                    return;
                }

                if (!state || !district) {
                    showMessage(message, "Please enter your state and district.");
                    return;
                }

                Object.assign(requestData, {
                    experienceYears,
                    state,
                    district,
                    bio
                });

                registerEndpoint = "/api/workers/register";

            } else {

                // Customer registration endpoint.
                registerEndpoint = RepairFlowConfig.API.AUTH.REGISTER;
            }

            setLoading(button, true, "Create Account →");
            showMessage(message, "");

            try {
                await RepairFlow.apiRequest(
                    registerEndpoint,
                    {
                        method: "POST",
                        body: JSON.stringify(requestData)
                    }
                );

                showMessage(
                    message,
                    "Registration successful! Please sign in.",
                    "success"
                );

                setTimeout(() => {
                    window.location.href = "login.html";
                }, 1000);

            } catch (error) {
                showMessage(
                    message,
                    error.message || "Unable to create your account."
                );

                setLoading(button, false, "Create Account →");
            }
        });
    }

});
