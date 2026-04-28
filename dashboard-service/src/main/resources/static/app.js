const state = {
    refreshTimer: null,
    toastTimer: null
};

const endpoints = {
    overview: "/api/dashboard/overview",
    createAdmission: "/api/dashboard/operations/patients",
    assignBed: patientId => `/api/dashboard/operations/patients/${encodeURIComponent(patientId)}/assign-bed`,
    transferPatient: patientId => `/api/dashboard/operations/patients/${encodeURIComponent(patientId)}/transfer`,
    planDischarge: patientId => `/api/dashboard/operations/patients/${encodeURIComponent(patientId)}/discharge-plan`,
    completeDischarge: patientId => `/api/dashboard/operations/patients/${encodeURIComponent(patientId)}/discharge-complete`,
    cleanBed: bedId => `/api/dashboard/operations/beds/${encodeURIComponent(bedId)}/clean`,
    createNotification: "/api/dashboard/operations/notifications",
    updateNotificationStatus: notificationId => `/api/dashboard/operations/notifications/${notificationId}/status`
};

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("refreshButton").addEventListener("click", loadOverview);

    bindForm("admissionForm", async formData => {
        await request(endpoints.createAdmission, {
            method: "POST",
            body: toJson({
                patientId: formData.get("patientId"),
                hospitalNumber: formData.get("hospitalNumber"),
                fullName: formData.get("fullName"),
                priority: formData.get("priority"),
                origin: formData.get("origin"),
                currentWard: formData.get("currentWard"),
                expectedDischargeDate: formData.get("expectedDischargeDate") || null
            })
        });
        return "Admission created successfully.";
    });

    bindForm("assignBedForm", async formData => {
        await request(endpoints.assignBed(formData.get("patientId")), {
            method: "PATCH",
            body: toJson({
                bedId: formData.get("bedId"),
                wardCode: formData.get("wardCode") || null,
                bedType: formData.get("bedType") || null
            })
        });
        return "Bed assigned and occupancy confirmed.";
    });

    bindForm("transferForm", async formData => {
        await request(endpoints.transferPatient(formData.get("patientId")), {
            method: "PATCH",
            body: toJson({
                targetWard: formData.get("targetWard"),
                targetBedId: formData.get("targetBedId") || null,
                bedType: formData.get("bedType") || null
            })
        });
        return "Transfer submitted successfully.";
    });

    bindForm("dischargePlanForm", async formData => {
        await request(endpoints.planDischarge(formData.get("patientId")), {
            method: "PATCH",
            body: toJson({
                plannedDate: formData.get("plannedDate")
            })
        });
        return "Discharge plan saved.";
    });

    bindForm("completeDischargeForm", async formData => {
        await request(endpoints.completeDischarge(formData.get("patientId")), {
            method: "PATCH"
        });
        return "Discharge finalized.";
    });

    bindForm("manualNotificationForm", async formData => {
        await request(endpoints.createNotification, {
            method: "POST",
            body: toJson({
                type: formData.get("type"),
                priority: formData.get("priority"),
                bedId: formData.get("bedId") || null,
                patientId: formData.get("patientId") || null,
                message: formData.get("message")
            })
        });
        return "Manual alert opened.";
    });

    document.getElementById("dischargePlanForm").plannedDate.valueAsDate = addDays(new Date(), 1);

    loadOverview();
    state.refreshTimer = setInterval(loadOverview, 30000);
});

async function loadOverview() {
    setSignal("Refreshing");
    try {
        const overview = await request(endpoints.overview);
        renderSummary(overview.summary);
        renderForecast(overview.capacityForecast);
        renderBeds(overview.beds);
        renderPatients(overview.patients);
        renderNotifications(overview.notifications);
        updateHero(overview.summary, overview.capacityForecast);
        document.getElementById("lastUpdated").textContent = `Updated ${new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}`;
        setSignal("Online");
    } catch (error) {
        setSignal("Attention Needed");
        showToast(error.message || "Failed to refresh dashboard.", true);
    }
}

function renderSummary(summary) {
    const cards = [
        { label: "Live Occupancy", value: `${formatPercent(summary.globalOccupancyRate)}`, subtext: `${summary.occupiedBeds} occupied of ${summary.totalBeds} total beds` },
        { label: "Free Capacity", value: `${summary.freeBeds}`, subtext: "Beds immediately available for assignment" },
        { label: "Waiting Patients", value: `${summary.waitingPatientsInEmergency}`, subtext: "Patients still waiting on placement" },
        { label: "Patients Without Bed", value: `${summary.patientsWithoutBed}`, subtext: "Requires assignment follow-up" },
        { label: "Planned Discharges", value: `${summary.plannedDischargesBeforeNoon}`, subtext: "Expected to open beds soon" },
        { label: "Beds In Cleaning", value: `${summary.bedsInCleaning}`, subtext: "Turnover work currently in progress" },
        { label: "Open Alerts", value: `${summary.openOperationalAlerts}`, subtext: `${summary.highPriorityOperationalAlerts} are high priority` },
        { label: "Forecast Occupancy", value: `${formatPercent(summary.predictedOccupancyRate)}`, subtext: summary.forecastRecommendation }
    ];

    document.getElementById("summaryCards").innerHTML = cards.map(card => `
        <article class="metric-card">
            <div class="metric-label">${escapeHtml(card.label)}</div>
            <div class="metric-value">${escapeHtml(card.value)}</div>
            <div class="metric-subtext">${escapeHtml(card.subtext)}</div>
        </article>
    `).join("");
}

function renderForecast(forecast) {
    const percent = clamp(Number(forecast.predictedOccupancyRate || 0), 0, 100);
    const circumference = 301.59;
    const offset = circumference - (percent / 100) * circumference;

    document.getElementById("forecastRing").style.strokeDashoffset = `${offset}`;
    document.getElementById("forecastPercent").textContent = formatPercent(percent);
    document.getElementById("predictedOccupiedBeds").textContent = `${forecast.predictedOccupiedBeds ?? 0}`;
    document.getElementById("remainingBeds").textContent = `${forecast.remainingBeds ?? 0}`;
    document.getElementById("forecastRisk").textContent = forecast.riskLevel || "-";
    document.getElementById("forecastRecommendation").textContent = forecast.recommendation || "No recommendation available.";
}

function renderBeds(beds) {
    const root = document.getElementById("bedBoard");
    if (!beds?.length) {
        root.innerHTML = `<div class="empty-state">No bed records available.</div>`;
        return;
    }

    root.innerHTML = beds.map(bed => {
        const status = String(bed.status || "").toLowerCase();
        const canClean = status === "cleaning" || status === "maintenance";
        return `
            <article class="bed-card">
                <div class="bed-card-header">
                    <div>
                        <h3>${escapeHtml(bed.code || bed.id || "Unknown Bed")}</h3>
                        <div class="bed-meta">Room ${escapeHtml(bed.roomNumber || "-")} - Ward ${escapeHtml(bed.wardCode || "-")}</div>
                    </div>
                    <span class="status-pill status-${status}">${escapeHtml(bed.status || "UNKNOWN")}</span>
                </div>
                <div class="bed-meta">
                    Type: <strong>${escapeHtml(bed.type || "-")}</strong><br>
                    Patient: <strong>${escapeHtml(bed.currentPatientId || "None")}</strong>
                </div>
                <div class="bed-actions">
                    <button class="btn btn-secondary" type="button" ${canClean ? "" : "disabled"} onclick="cleanBed('${escapeJs(bed.id)}')">Mark Clean</button>
                </div>
            </article>
        `;
    }).join("");
}

function renderPatients(patients) {
    const body = document.getElementById("patientsTableBody");
    if (!patients?.length) {
        body.innerHTML = `<tr><td colspan="6"><div class="empty-state">No patients found.</div></td></tr>`;
        return;
    }

    body.innerHTML = patients.map(patient => {
        const status = String(patient.status || "").toLowerCase();
        const priority = String(patient.priority || "").toLowerCase();
        return `
            <tr>
                <td>
                    <div class="patient-name">${escapeHtml(patient.fullName || patient.patientId || "Unknown")}</div>
                    <div class="patient-subtitle">${escapeHtml(patient.patientId || "-")} - ${escapeHtml(patient.hospitalNumber || "-")}</div>
                </td>
                <td><span class="status-pill status-${priority}">${escapeHtml(patient.priority || "-")}</span></td>
                <td>${escapeHtml(patient.currentWard || "-")}</td>
                <td><span class="status-pill status-${status}">${escapeHtml(patient.status || "-")}</span></td>
                <td>${escapeHtml(patient.assignedBedId || "Unassigned")}</td>
                <td>${formatDate(patient.expectedDischargeDate)}</td>
            </tr>
        `;
    }).join("");
}

function renderNotifications(notifications) {
    const list = document.getElementById("alertsList");
    if (!notifications?.length) {
        list.innerHTML = `<div class="empty-state">No alerts are open right now.</div>`;
        return;
    }

    list.innerHTML = notifications.map(alert => {
        const status = String(alert.status || "").toLowerCase();
        const priority = String(alert.priority || "").toLowerCase();
        return `
            <article class="alert-card">
                <div class="alert-topline">
                    <div>
                        <h3>${escapeHtml(alert.type || "Alert")}</h3>
                        <div class="alert-copy">${escapeHtml(alert.message || "No message")}</div>
                    </div>
                    <span class="status-pill status-${status}">${escapeHtml(alert.status || "-")}</span>
                </div>
                <div class="alert-meta">
                    <span class="status-pill status-${priority}">${escapeHtml(alert.priority || "-")}</span>
                    <span class="chip">Bed ${escapeHtml(alert.bedId || "n/a")}</span>
                    <span class="chip">Patient ${escapeHtml(alert.patientId || "n/a")}</span>
                </div>
                <div class="alert-actions">
                    <button class="btn btn-secondary" type="button" ${status === "in_progress" ? "disabled" : ""} onclick="updateNotificationStatus(${Number(alert.id)}, 'IN_PROGRESS')">Start</button>
                    <button class="btn btn-primary" type="button" ${status === "resolved" ? "disabled" : ""} onclick="updateNotificationStatus(${Number(alert.id)}, 'RESOLVED')">Resolve</button>
                </div>
            </article>
        `;
    }).join("");
}

function updateHero(summary, forecast) {
    document.getElementById("forecastRiskHero").textContent = forecast.riskLevel || "-";
    document.getElementById("forecastRecommendationHero").textContent = forecast.recommendation || "No forecast recommendation available.";
    const signal = summary.openOperationalAlerts > 0
        ? `${summary.openOperationalAlerts} alerts open`
        : "All clear";
    document.getElementById("signalValue").textContent = signal;
}

function setSignal(text) {
    document.getElementById("signalValue").textContent = text;
}

function bindForm(formId, handler) {
    const form = document.getElementById(formId);
    form.addEventListener("submit", async event => {
        event.preventDefault();
        const submitButton = form.querySelector("button[type='submit']");
        submitButton.disabled = true;
        const originalText = submitButton.textContent;
        submitButton.textContent = "Working...";

        try {
            const message = await handler(new FormData(form));
            form.reset();
            if (formId === "dischargePlanForm") {
                form.plannedDate.valueAsDate = addDays(new Date(), 1);
            }
            showToast(message);
            await loadOverview();
        } catch (error) {
            showToast(error.message || "Action failed.", true);
        } finally {
            submitButton.disabled = false;
            submitButton.textContent = originalText;
        }
    });
}

async function cleanBed(bedId) {
    try {
        await request(endpoints.cleanBed(bedId), { method: "PATCH" });
        showToast(`Bed ${bedId} marked clean.`);
        await loadOverview();
    } catch (error) {
        showToast(error.message || "Unable to clean bed.", true);
    }
}

async function updateNotificationStatus(notificationId, status) {
    try {
        await request(endpoints.updateNotificationStatus(notificationId), {
            method: "PATCH",
            body: toJson({ status })
        });
        showToast(`Alert ${notificationId} moved to ${status}.`);
        await loadOverview();
    } catch (error) {
        showToast(error.message || "Unable to update alert.", true);
    }
}

async function request(url, options = {}) {
    const response = await fetch(url, {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    if (!response.ok) {
        throw new Error(await extractError(response));
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

async function extractError(response) {
    try {
        const payload = await response.json();
        const message = payload.error || payload.message || JSON.stringify(payload);
        try {
            const nested = JSON.parse(message);
            return nested.error || nested.message || message;
        } catch (nestedError) {
            return message;
        }
    } catch (error) {
        return `${response.status} ${response.statusText}`;
    }
}

function showToast(message, isError = false) {
    const toast = document.getElementById("toast");
    toast.textContent = message;
    toast.style.background = isError ? "rgba(194, 75, 67, 0.94)" : "rgba(20, 34, 27, 0.92)";
    toast.classList.add("visible");
    clearTimeout(state.toastTimer);
    state.toastTimer = setTimeout(() => toast.classList.remove("visible"), 2800);
}

function formatPercent(value) {
    return `${Math.round(Number(value || 0))}%`;
}

function formatDate(value) {
    if (!value) {
        return "Not planned";
    }

    return new Date(value).toLocaleDateString(undefined, {
        year: "numeric",
        month: "short",
        day: "numeric"
    });
}

function addDays(date, days) {
    const next = new Date(date);
    next.setDate(next.getDate() + days);
    return next;
}

function clamp(value, min, max) {
    return Math.min(Math.max(value, min), max);
}

function toJson(payload) {
    return JSON.stringify(payload);
}

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function escapeJs(value) {
    return String(value ?? "")
        .replaceAll("\\", "\\\\")
        .replaceAll("'", "\\'");
}

window.cleanBed = cleanBed;
window.updateNotificationStatus = updateNotificationStatus;
