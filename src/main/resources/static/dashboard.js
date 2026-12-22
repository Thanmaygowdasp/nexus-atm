
const accountNumber = sessionStorage.getItem("accountNumber");

const balanceElement = document.getElementById("balance");
const accountDisplay = document.getElementById("accountDisplay");
const message = document.getElementById("message");

if (!accountNumber) {
    window.location.href = "index.html";
} else {
    accountDisplay.textContent = "Account: " + accountNumber;
    loadBalance();
}

async function loadBalance() {
    try {
        const response = await fetch(
            `/api/customers/${accountNumber}/balance`
        );

        if (!response.ok) {
            throw new Error("Unable to fetch balance");
        }

        const balance = await response.json();

        balanceElement.textContent =
            "₹ " + Number(balance).toLocaleString("en-IN", {
                minimumFractionDigits: 2
            });

    } catch (error) {
        message.textContent = "Unable to load account balance.";
        message.style.color = "#ff6b6b";
    }
}
function togglePinPanel() {
    const panel = document.getElementById("pinPanel");

    panel.style.display =
        panel.style.display === "none" ? "block" : "none";
}

async function depositMoney() {
    const amount = Number(document.getElementById("depositAmount").value);

    if (amount <= 0) {
        message.textContent = "Enter a valid amount.";
        return;
    }

    try {
        const response = await fetch(
            `/api/customers/${accountNumber}/deposit?amount=${amount}`,
            { method: "POST" }
        );

        if (!response.ok) throw new Error();

        message.textContent = "Deposit successful!";
        message.style.color = "#28b5ff";

        document.getElementById("depositAmount").value = "";
        await loadBalance();
        await loadAtmCash();

    } catch (error) {
        message.textContent = "Deposit failed. Please try again.";
        message.style.color = "#ff6b6b";
    }
}

async function withdrawMoney() {
    const amount = Number(document.getElementById("withdrawAmount").value);

    if (amount <= 0) {
        message.textContent = "Enter a valid amount.";
        return;
    }

    try {
        const response = await fetch(
            `/api/customers/${accountNumber}/withdraw?amount=${amount}`,
            { method: "POST" }
        );

        if (!response.ok) throw new Error();

        message.textContent = "Withdrawal successful!";
        message.style.color = "#28b5ff";

        document.getElementById("withdrawAmount").value = "";
        await loadBalance();
        await loadAtmCash();

    } catch (error) {
        message.textContent = "Withdrawal failed. Check your balance.";
        message.style.color = "#ff6b6b";
        message.style.fontSize = '23px'
    }
}

async function getTransactions() {
    const transactionsDiv = document.getElementById("transactions");

    try {
        const response = await fetch(
            `/api/customers/${accountNumber}/transactions`
        );

        if (!response.ok) throw new Error();

        const transactions = await response.json();

        transactionsDiv.innerHTML = "";

        if (transactions.length === 0) {
            transactionsDiv.textContent = "No transactions yet.";
            return;
        }

        transactions.forEach(transaction => {
            const item = document.createElement("div");
            item.className = "transaction-item";

            const details = document.createElement("div");
            details.textContent =
                `${transaction.type} — ₹${Number(transaction.amount).toLocaleString("en-IN")}`;

            const date = document.createElement("small");
            date.textContent =
                new Date(transaction.transactionDate).toLocaleString("en-IN");

            item.appendChild(details);
            item.appendChild(date);
            transactionsDiv.appendChild(item);
        });

    } catch (error) {
        transactionsDiv.textContent =
            "Unable to load transaction history.";
    }
}

async function changePin() {
    const oldPin = document.getElementById("oldPin").value;
    const newPin = document.getElementById("newPin").value;

    if (!/^\d{4}$/.test(oldPin) || !/^\d{4}$/.test(newPin)) {
        message.textContent = "Both PINs must contain exactly 4 digits.";
        message.style.color = "#ff6b6b";
        return;
    }

    try {
        const response = await fetch("/api/customers/change-pin", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                accountNumber: accountNumber,
                oldPin: oldPin,
                newPin: newPin
            })
        });

        const result = await response.text();

        message.textContent = result;
        message.style.color = result.includes("successfully")
            ? "#28b5ff"
            : "#ff6b6b";

        if (result.includes("successfully")) {
            document.getElementById("oldPin").value = "";
            document.getElementById("newPin").value = "";
            document.getElementById("pinPanel").style.display = "none";
        }

    } catch (error) {
        message.textContent = "Unable to change PIN.";
        message.style.color = "#ff6b6b";
    }
}

function logout() {
    sessionStorage.removeItem("accountNumber");
    window.location.href = "index.html";
}

async function loadAtmCash() {
    try {
        const response = await fetch("/api/atm/cash");

        if (!response.ok) {
            throw new Error("Unable to fetch ATM cash");
        }

        const data = await response.json();

        document.getElementById("atmCash").textContent =
            "₹ " + Number(data.availableCash).toLocaleString("en-IN");

        const status = document.getElementById("cashStatus");

        status.textContent = data.status;

        if (data.status === "LOW CASH") {
            status.style.color = "#ff6b6b";
        } else {
            status.style.color = "#28b5ff";
        }

    } catch (error) {
        document.getElementById("cashStatus").textContent =
            "Unable to load ATM status";
    }
}

loadAtmCash();
