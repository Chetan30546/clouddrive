
const API_URL = "http://localhost:8081";

// ================= REGISTER =================

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const name = document.getElementById("fullName").value.trim();
        const email = document.getElementById("registerEmail").value.trim();
        const password = document.getElementById("registerPassword").value;
        const confirmPassword = document.getElementById("confirmPassword").value;

        if (password.length < 8) {
            alert("Password must contain at least 8 characters.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match.");
            return;
        }

        try {
            const response = await fetch(API_URL + "/api/users/register", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name: name,
                    email: email,
                    password: password
                })
            });

            const data = await response.text();

            if (response.ok) {
                alert(data);
                window.location.href = "login.html";
            } else {
                alert(data || "Registration failed!");
            }

        } catch (error) {
            console.error(error);
            alert("Unable to connect to server.");
        }
    });
}


// ================= LOGIN =================

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;

        try {
            const response = await fetch(API_URL + "/api/users/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    email: email,
                    password: password
                })
            });

            const data = await response.json();

            if (response.ok && data.token) {
                localStorage.setItem("token", data.token);
                localStorage.setItem("email", email);

                alert("Login successful!");

                window.location.href = "dashboard.html";
            } else {
                alert(data.message || "Invalid email or password!");
            }

        } catch (error) {
            console.error(error);
            alert("Unable to connect to server.");
        }
    });
}


// ================= DASHBOARD =================

const fileInput = document.getElementById("fileInput");

if (fileInput) {

    const token = localStorage.getItem("token");

    if (!token) {
        alert("Please login first!");
        window.location.href = "login.html";
    }

    const fileList = document.getElementById("fileList");

    function formatSize(bytes) {
        if (bytes < 1024 * 1024) {
            return (bytes / 1024).toFixed(1) + " KB";
        }

        return (bytes / (1024 * 1024)).toFixed(2) + " MB";
    }

    // DISPLAY FILES
    async function loadFiles() {

        try {
            const response = await fetch(API_URL + "/api/files", {
                method: "GET",
                headers: {
                    "Authorization": "Bearer " + token
                }
            });

            if (!response.ok) {
                alert("Unable to load files. Please login again.");
                return;
            }

            const files = await response.json();

            fileList.innerHTML = "";

            if (files.length === 0) {
                fileList.innerHTML =
                    '<tr class="empty-row"><td colspan="4">No files yet. Select Upload files to add one.</td></tr>';
            }

            let totalBytes = 0;

            files.forEach(file => {

                totalBytes += file.fileSize;

                const row = document.createElement("tr");

                const nameCell = document.createElement("td");
                const typeCell = document.createElement("td");
                const sizeCell = document.createElement("td");
                const actionCell = document.createElement("td");

                nameCell.className = "file-name";
                nameCell.textContent = "📄 " + file.fileName;

                typeCell.textContent = file.fileType;
                sizeCell.textContent = formatSize(file.fileSize);

                // DOWNLOAD BUTTON
                const download = document.createElement("button");
                download.className = "file-action";
                download.textContent = "Download";

                download.addEventListener("click", async function () {

                    const downloadResponse = await fetch(
                        API_URL + "/api/files/" + file.id + "/download",
                        {
                            headers: {
                                "Authorization": "Bearer " + token
                            }
                        }
                    );

                    if (downloadResponse.ok) {
                        const blob = await downloadResponse.blob();

                        const url = URL.createObjectURL(blob);

                        const link = document.createElement("a");
                        link.href = url;
                        link.download = file.fileName;
                        link.click();

                        URL.revokeObjectURL(url);
                    } else {
                        alert("Download failed!");
                    }
                });

                // DELETE BUTTON
                const remove = document.createElement("button");
                remove.className = "file-action";
                remove.textContent = "Delete";

                remove.addEventListener("click", async function () {

                    if (!confirm("Are you sure you want to delete this file?")) {
                        return;
                    }

                    const deleteResponse = await fetch(
                        API_URL + "/api/files/" + file.id,
                        {
                            method: "DELETE",
                            headers: {
                                "Authorization": "Bearer " + token
                            }
                        }
                    );

                    if (deleteResponse.ok) {
                        alert("File deleted successfully!");
                        loadFiles();
                    } else {
                        alert("File deletion failed!");
                    }
                });

                actionCell.append(download, remove);

                row.append(nameCell, typeCell, sizeCell, actionCell);

                fileList.appendChild(row);
            });

            const mb = totalBytes / (1024 * 1024);
            const display = mb < 0.01 ? "0 MB" : mb.toFixed(2) + " MB";

            document.getElementById("totalFiles").textContent = files.length;
            document.getElementById("storageUsedLarge").textContent = display;
            document.getElementById("usedStorage").textContent = display;

            document.getElementById("storageProgress").style.width =
                Math.min((totalBytes / (5 * 1024 ** 3)) * 100, 100) + "%";

        } catch (error) {
            console.error(error);
            alert("Unable to load files.");
        }
    }


    // UPLOAD FILE
    fileInput.addEventListener("change", async function () {

        const selectedFiles = Array.from(fileInput.files);

        for (const file of selectedFiles) {

            const formData = new FormData();
            formData.append("file", file);

            try {
                const response = await fetch(API_URL + "/api/files/upload", {
                    method: "POST",
                    headers: {
                        "Authorization": "Bearer " + token
                    },
                    body: formData
                });

                if (response.ok) {
                    alert(file.name + " uploaded successfully!");
                } else {
                    alert("Upload failed for " + file.name);
                }

            } catch (error) {
                console.error(error);
                alert("Unable to upload file.");
            }
        }

        fileInput.value = "";
        loadFiles();
    });

    loadFiles();
}


// ================= USER NAME =================

const userName = document.getElementById("userName");

if (userName) {
    const email = localStorage.getItem("email");
    userName.textContent = email ? email.split("@")[0] : "User";
}


// ================= LOGOUT =================

const logoutButton = document.getElementById("logoutButton");

if (logoutButton) {
    logoutButton.addEventListener("click", function () {

        localStorage.removeItem("token");
        localStorage.removeItem("email");

        window.location.href = "login.html";
    });
}
