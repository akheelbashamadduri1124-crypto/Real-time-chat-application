document
    .getElementById("loginForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const usernameOrEmail =
            document.getElementById("usernameOrEmail").value.trim();

        const password =
            document.getElementById("password").value;

        const errorMessage =
            document.getElementById("errorMessage");

        errorMessage.classList.add("d-none");
        errorMessage.textContent = "";

        try {

            const response = await fetch("/api/auth/login", {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    usernameOrEmail: usernameOrEmail,
                    password: password
                })
            });

            const data = await response.json();

            if (!response.ok) {

                throw new Error(
                    data.error || "Login failed"
                );
            }

            localStorage.setItem(
                "token",
                data.token
            );

            localStorage.setItem(
                "userId",
                data.userId
            );

            localStorage.setItem(
                "username",
                data.username
            );

            localStorage.setItem(
                "email",
                data.email
            );

            window.location.href = "/chat.html";

        } catch (error) {

            errorMessage.textContent =
                error.message;

            errorMessage.classList.remove("d-none");
        }
    });