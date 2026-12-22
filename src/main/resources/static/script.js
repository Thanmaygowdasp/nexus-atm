
const loginForm = document.getElementById("loginForm");
const message = document.getElementById("message");

loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const accountNumber = document.getElementById("accountNumber").value;
    const pin = document.getElementById("pin").value;

    try {
        const response = await fetch("/api/customers/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                accountNumber: accountNumber,
                pin: pin
            })
        });

        const result = await response.text();

        if (result.includes("Login successful")) {
            message.textContent = result;
            message.style.color = "#28b5ff";

            sessionStorage.setItem("accountNumber", accountNumber);
            setTimeout(() => {
                window.location.href = "dashboard.html";
            }, 1000);

        } else {
            message.textContent = "Invalid account number or PIN. Please try again.";
            message.style.color = "#ff6b6b";
        }

        if (response.ok && result.includes("Login successful")) {
            sessionStorage.setItem("accountNumber", accountNumber);
        }

    } catch (error) {
        message.textContent = "Unable to connect to server.";
        message.style.color = "#ff6b6b";
    }
});

function showRegistration() {
    document.getElementById("loginForm").style.display = "none";
    document.querySelector(".register-link").style.display = "none";
    document.getElementById("registrationBox").style.display = "block";
    message.textContent = "";
}

function showLogin() {
    document.getElementById("loginForm").style.display = "block";
    document.querySelector(".register-link").style.display = "block";
    document.getElementById("registrationBox").style.display = "none";
    message.textContent = "";
}

document.getElementById("registrationForm").addEventListener("submit", async function(event) {
    event.preventDefault();

    const customer = {
        fullName: document.getElementById("fullName").value,
        email: document.getElementById("email").value,
        accountNumber: document.getElementById("newAccountNumber").value,
        pin: document.getElementById("newCustomerPin").value
    };

    try {
        const response = await fetch("/api/customers", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(customer)
        });

        if (!response.ok) {
            throw new Error("Registration failed. Check your details.");
        }

        message.textContent = "Account created successfully! Please login.";
        message.style.color = "#28b5ff";

        document.getElementById("registrationForm").reset();
        showLogin();

        message.textContent = "Account created successfully! Please login.";
        message.style.color = "#28b5ff";

    } catch (error) {
        message.textContent = error.message;
        message.style.color = "#ff6b6b";
    }
});
