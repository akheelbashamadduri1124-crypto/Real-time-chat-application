document
    .getElementById("registerForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const username =
            document.getElementById("username").value.trim();

        const email =
            document.getElementById("email").value.trim();

        const password =
            document.getElementById("password").value;

        const confirmPassword =
            document.getElementById("confirmPassword").value;

        const errorMessage =
            document.getElementById("errorMessage");

        errorMessage.classList.add("d-none");
        errorMessage.textContent = "";

        if (password !== confirmPassword) {
            errorMessage.textContent =
                "Passwords do not match.";

            errorMessage.classList.remove("d-none");
            return;
        }

        try {

            const response = await fetch("/api/auth/register", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    username: username,
                    email: email,
                    password: password,
                    confirmPassword: confirmPassword
                })
            });

            const data = await response.json();

            if (!response.ok) {

                if (data.errors) {

                    const messages =
                        Object.values(data.errors);

                    throw new Error(messages.join(" "));
                }

                throw new Error(
                    data.error || "Registration failed"
                );
            }

            alert("Registration successful. Please login.");

            window.location.href = "/login.html";

        } catch (error) {

            errorMessage.textContent =
                error.message;

            errorMessage.classList.remove("d-none");
        }
    });