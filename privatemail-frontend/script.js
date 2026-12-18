
const API_BASE_URL = "http://localhost:8080/api";

const aliasForm = document.getElementById("aliasForm");
const createButton = document.getElementById("createButton");
const refreshButton = document.getElementById("refreshButton");
const aliasTableBody = document.getElementById("aliasTableBody");
const formMessage = document.getElementById("formMessage");

const totalAliases = document.getElementById("totalAliases");
const activeAliases = document.getElementById("activeAliases");
const inactiveAliases = document.getElementById("inactiveAliases");
const aliasCount = document.getElementById("aliasCount");

// Display dashboard messages
function showMessage(message, type) {
    formMessage.textContent = message;
    formMessage.className = `message ${type}`;
}

// Read backend error messages safely
async function getErrorMessage(response, fallbackMessage) {
    try {
        const contentType = response.headers.get("content-type") || "";

        if (contentType.includes("application/json")) {
            const data = await response.json();
            return data.error || fallbackMessage;
        }

        const text = await response.text();
        return text || fallbackMessage;

    } catch (error) {
        return fallbackMessage;
    }
}

// Load aliases from Spring Boot
async function loadAliases() {
    aliasTableBody.innerHTML = `
        <tr>
            <td colspan="5" class="empty-state">Loading aliases...</td>
        </tr>
    `;

    try {
        const response = await fetch(`${API_BASE_URL}/aliases`);

        if (!response.ok) {
            throw new Error(
                await getErrorMessage(
                    response,
                    "Could not load aliases."
                )
            );
        }

        const aliases = await response.json();
        displayAliases(aliases);

    } catch (error) {
        aliasTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-state">
                    ${error.message === "Failed to fetch"
                        ? "Unable to connect to PrivateMail backend. Make sure Spring Boot is running."
                        : "Unable to load aliases. Please try again."}
                </td>
            </tr>
        `;

        totalAliases.textContent = "—";
        activeAliases.textContent = "—";
        inactiveAliases.textContent = "—";
        aliasCount.textContent = "Connection unavailable";

        console.error("Alias loading error:", error);
    }
}

// Display aliases
function displayAliases(aliases) {
    const activeCount = aliases.filter(alias => alias.active).length;
    const inactiveCount = aliases.length - activeCount;

    totalAliases.textContent = aliases.length;
    activeAliases.textContent = activeCount;
    inactiveAliases.textContent = inactiveCount;

    aliasCount.textContent =
        `${aliases.length} ${aliases.length === 1 ? "alias" : "aliases"}`;

    if (aliases.length === 0) {
        aliasTableBody.innerHTML = `
            <tr>
                <td colspan="5" class="empty-state">
                    No aliases found. Create your first email alias above.
                </td>
            </tr>
        `;
        return;
    }

    aliasTableBody.innerHTML = "";

    aliases.forEach(alias => {
        const row = document.createElement("tr");

        const websiteCell = document.createElement("td");
        websiteCell.className = "website-cell";
        websiteCell.textContent = alias.websiteName || "Unnamed website";

        const emailCell = document.createElement("td");
        emailCell.className = "alias-email";
        emailCell.textContent = alias.aliasEmail || "Not available";

        const dateCell = document.createElement("td");

        if (alias.createdAt) {
            const date = new Date(alias.createdAt);
            dateCell.textContent = Number.isNaN(date.getTime())
                ? "Unknown"
                : date.toLocaleDateString();
        } else {
            dateCell.textContent = "Unknown";
        }

        const statusCell = document.createElement("td");
        const statusBadge = document.createElement("span");

        statusBadge.className = alias.active
            ? "status-badge active"
            : "status-badge inactive";

        statusBadge.textContent = alias.active ? "Active" : "Inactive";
        statusCell.appendChild(statusBadge);

        const actionCell = document.createElement("td");
        actionCell.className = "action-buttons";

        // Copy button
        const copyButton = document.createElement("button");
        copyButton.className = "copy-button";
        copyButton.textContent = "Copy";

        copyButton.addEventListener("click", async () => {
            try {
                await navigator.clipboard.writeText(alias.aliasEmail);
                copyButton.textContent = "Copied!";

                setTimeout(() => {
                    copyButton.textContent = "Copy";
                }, 1500);

            } catch (error) {
                alert("Could not copy the address. Please copy it manually.");
            }
        });

        // Activate / Deactivate button
        const toggleButton = document.createElement("button");

        toggleButton.className = alias.active
            ? "deactivate-button"
            : "activate-button";

        toggleButton.textContent = alias.active
            ? "Deactivate"
            : "Activate";

        toggleButton.addEventListener("click", async () => {
            const action = alias.active ? "deactivate" : "activate";

            const confirmed = confirm(
                alias.active
                    ? `Deactivate ${alias.aliasEmail}? Incoming forwarding for this alias will stop.`
                    : `Reactivate ${alias.aliasEmail}?`
            );

            if (!confirmed) return;

            toggleButton.disabled = true;
            toggleButton.textContent = "Please wait...";

            try {
                const response = await fetch(
                    `${API_BASE_URL}/aliases/${alias.id}/${action}`,
                    { method: "PUT" }
                );

                if (!response.ok) {
                    throw new Error(
                        await getErrorMessage(
                            response,
                            "Could not update alias status."
                        )
                    );
                }

                showMessage(
                    `Alias ${action === "activate" ? "activated" : "deactivated"} successfully.`,
                    "success"
                );

                await loadAliases();

            } catch (error) {
                alert(error.message || "Could not update alias.");
                await loadAliases();
            }
        });

        // Delete button
        const deleteButton = document.createElement("button");
        deleteButton.className = "delete-button";
        deleteButton.textContent = "Delete";

        deleteButton.addEventListener("click", async () => {
            const confirmed = confirm(
                `Permanently delete ${alias.aliasEmail}?\n\nThis removes the alias from addy.io and your local database. This action cannot be undone.`
            );

            if (!confirmed) return;

            deleteButton.disabled = true;
            deleteButton.textContent = "Deleting...";

            try {
                const response = await fetch(
                    `${API_BASE_URL}/aliases/${alias.id}`,
                    { method: "DELETE" }
                );

                if (!response.ok) {
                    throw new Error(
                        await getErrorMessage(
                            response,
                            "Could not delete alias."
                        )
                    );
                }

                showMessage("Alias deleted successfully.", "success");
                await loadAliases();

            } catch (error) {
                alert(error.message || "Could not delete alias.");
                await loadAliases();
            }
        });

        actionCell.append(
            copyButton,
            toggleButton,
            deleteButton
        );

        row.append(
            websiteCell,
            emailCell,
            dateCell,
            statusCell,
            actionCell
        );

        aliasTableBody.appendChild(row);
    });
}

// Create a real alias through addy.io
aliasForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const websiteName = document.getElementById("websiteName").value.trim();
    const websiteUrl = document.getElementById("websiteUrl").value.trim();

    if (!websiteName) {
        showMessage("Please enter a website name.", "error");
        return;
    }

    createButton.disabled = true;
    createButton.textContent = "Creating alias...";
    formMessage.className = "message hidden";

    try {
        const params = new URLSearchParams();
        params.append("websiteName", websiteName);

        if (websiteUrl) {
            params.append("websiteUrl", websiteUrl);
        }

        const response = await fetch(
            `${API_BASE_URL}/aliases/create?${params.toString()}`,
            { method: "POST" }
        );

        if (!response.ok) {
            throw new Error(
                await getErrorMessage(
                    response,
                    "Alias creation failed."
                )
            );
        }

        const createdAlias = await response.json();

        showMessage(
            `Alias created successfully: ${createdAlias.aliasEmail}`,
            "success"
        );

        aliasForm.reset();
        await loadAliases();

    } catch (error) {
        console.error("Alias creation error:", error);

        showMessage(
            error.message || "Something went wrong while creating the alias.",
            "error"
        );

    } finally {
        createButton.disabled = false;
        createButton.innerHTML = "<span>＋</span> Create email alias";
    }
});

// Refresh aliases
refreshButton.addEventListener("click", loadAliases);

// Initial dashboard load
loadAliases();
