
const tokenForm = document.getElementById("tokenForm");
const result = document.getElementById("result");

tokenForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const customerName = document.getElementById("customerName").value;
    const service = document.getElementById("service").value;

    try {
        const response = await fetch("http://localhost:8080/api/token", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                customerName: customerName,
                service: service
            })
        });

        if (!response.ok) {
            throw new Error("Token generation failed");
        }

        const data = await response.json();

        result.innerHTML = `
            <h3>Booking Successful!</h3>
            <p>Welcome, ${data.customerName}!</p>
            <h2>Your Token: ${data.tokenNumber}</h2>
            <p>Service: ${data.service}</p>
            <p>${data.message}</p>
        `;

    } catch (error) {
        result.innerHTML = "<p>Unable to connect to backend. Please try again.</p>";
        console.error(error);
    }
});
