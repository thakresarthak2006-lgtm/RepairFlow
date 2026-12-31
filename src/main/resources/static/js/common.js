
/* =========================================================
   REPAIRFLOW — SHARED FRONTEND FUNCTIONS
========================================================= */

"use strict";

const RepairFlow = (() => {

    const config = window.RepairFlowConfig;

    if (!config) {
        console.error("RepairFlowConfig missing. Load config.js first.");
    }

    // ---------- STORAGE ----------

    function getToken() {
        return localStorage.getItem(config.STORAGE.TOKEN) ||
            sessionStorage.getItem(config.STORAGE.TOKEN);
    }

    function getUser() {
        const rawUser =
            localStorage.getItem(config.STORAGE.USER) ||
            sessionStorage.getItem(config.STORAGE.USER);

        if (!rawUser) return null;

        try {
            return JSON.parse(rawUser);
        } catch (error) {
            console.error("Invalid saved user data:", error);
            return null;
        }
    }

    function saveSession(token, user, remember = true) {
        clearSession();

        const storage = remember ? localStorage : sessionStorage;

        storage.setItem(config.STORAGE.TOKEN, token);
        storage.setItem(config.STORAGE.USER, JSON.stringify(user));
    }

    function clearSession() {
        localStorage.removeItem(config.STORAGE.TOKEN);
        localStorage.removeItem(config.STORAGE.USER);

        sessionStorage.removeItem(config.STORAGE.TOKEN);
        sessionStorage.removeItem(config.STORAGE.USER);
    }

    function isLoggedIn() {
        return Boolean(getToken() && getUser());
    }

    function getRole() {
        const user = getUser();
        return user?.role ? String(user.role).toUpperCase() : null;
    }

    // ---------- ROLE NAVIGATION ----------

    function getDashboardUrl(role = getRole()) {
        if (role === "CUSTOMER") {
            return "customer-dashboard.html";
        }

        if (role === "WORKER") {
            return "worker-dashboard.html";
        }

        if (role === "ADMIN") {
            return "admin-dashboard.html";
        }

        return "login.html";
    }

    function redirectToDashboard() {
        window.location.href = getDashboardUrl();
    }

    function requireLogin() {
        if (!isLoggedIn()) {
            const currentPage =
                window.location.pathname.split("/").pop() || "index.html";

            window.location.href =
                `login.html?redirect=${encodeURIComponent(currentPage)}`;

            return false;
        }

        return true;
    }

    function requireRole(...allowedRoles) {
        if (!requireLogin()) return false;

        const role = getRole();

        if (!allowedRoles.includes(role)) {
            redirectToDashboard();
            return false;
        }

        return true;
    }

    // ---------- LOGOUT ----------

    function logout() {
        clearSession();
        window.location.href = "index.html";
    }

    // ---------- API REQUEST HELPER ----------

    async function apiRequest(endpoint, options = {}) {
        const token = getToken();

        const headers = {
            ...(options.headers || {})
        };

        if (!(options.body instanceof FormData) && options.body !== undefined) {
            headers["Content-Type"] = "application/json";
        }

        if (token) {
            headers["Authorization"] = `Bearer ${token}`;
        }

        const response = await fetch(
            `${config.BASE_URL}${endpoint}`,
            {
                ...options,
                headers
            }
        );

        const contentType = response.headers.get("content-type") || "";

        let data = null;

        if (contentType.includes("application/json")) {
            data = await response.json();
        } else {
            data = await response.text();
        }

        if (!response.ok) {
            const message =
                data?.message ||
                data?.error ||
                (typeof data === "string" && data) ||
                `Request failed (${response.status})`;

            throw new Error(message);
        }

        return data;
    }

    // ---------- NAVBAR ----------

    function setupNavbar() {
        const loggedIn = isLoggedIn();
        const user = getUser();
        const role = getRole();

        document.querySelectorAll("[data-auth='guest']").forEach(element => {
            element.classList.toggle("hidden", loggedIn);
        });

        document.querySelectorAll("[data-auth='user']").forEach(element => {
            element.classList.toggle("hidden", !loggedIn);
        });

        document.querySelectorAll("[data-user-name]").forEach(element => {
            element.textContent = user?.fullName || user?.name || "User";
        });

        document.querySelectorAll("[data-user-role]").forEach(element => {
            element.textContent = role || "";
        });

        document.querySelectorAll("[data-dashboard-link]").forEach(element => {
            element.href = getDashboardUrl(role);
        });

        document.querySelectorAll("[data-logout]").forEach(button => {
            button.addEventListener("click", logout);
        });
    }

    // ---------- ACTIVE NAV LINK ----------

    function setActiveNavigation() {
        const currentPage =
            window.location.pathname.split("/").pop() || "index.html";

        document.querySelectorAll("[data-nav-link]").forEach(link => {
            const target = link.getAttribute("href");

            if (target === currentPage) {
                link.classList.add("active");
            } else {
                link.classList.remove("active");
            }
        });
    }

    // ---------- INITIALIZE ----------

    function init() {
        if (!config) return;

        setupNavbar();
        setActiveNavigation();
    }

    document.addEventListener("DOMContentLoaded", init);

    return Object.freeze({
        getToken,
        getUser,
        getRole,
        saveSession,
        clearSession,
        isLoggedIn,
        getDashboardUrl,
        redirectToDashboard,
        requireLogin,
        requireRole,
        logout,
        apiRequest,
        setupNavbar
    });

})();

window.RepairFlow = RepairFlow;
