
/* =========================================================
   REPAIRFLOW — API CONFIGURATION
========================================================= */

"use strict";

const RepairFlowConfig = Object.freeze({
    BASE_URL: window.location.origin,

    API: Object.freeze({
        AUTH: {
            REGISTER: "/api/auth/register",
            LOGIN: "/api/auth/login"
        },

        CATEGORIES: "/api/categories",
        WORKERS: "/api/workers",
        WORKER_SEARCH: "/api/workers/search",

        BOOKINGS: "/api/bookings",

        CUSTOMER_DASHBOARD: "/api/bookings/customer",
        CUSTOMER_BOOKINGS: "/api/bookings/customer",

        WORKER_DASHBOARD: "/api/dashboard/worker",

        WORKER_OFFERINGS: "/api/worker/offerings",
        WORKER_AVAILABILITY: "/api/worker/availability"
    }),

    STORAGE: Object.freeze({
        TOKEN: "repairflowToken",
        USER: "repairflowUser"
    }),

    PAGES: Object.freeze({
        HOME: "index.html",
        LOGIN: "login.html",
        REGISTER: "register.html",
        WORKERS: "workers.html",
        CUSTOMER_DASHBOARD: "customer-dashboard.html",
        WORKER_DASHBOARD: "worker-dashboard.html"
    })
});

window.RepairFlowConfig = RepairFlowConfig;
