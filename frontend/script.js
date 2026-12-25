
const tokenForm = document.getElementById("tokenForm");
const result = document.getElementById("result");

async function speakAnnouncement(text, languageCode) {

    try {
        const response = await fetch(
            "http://localhost:8080/api/sarvam/speak",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    text: text,
                    languageCode: languageCode
                })
            }
        );

        if (!response.ok) {
            throw new Error("Voice generation failed");
        }

        const data = await response.json();

        if (!data.audios || !data.audios[0]) {
            throw new Error("No audio received");
        }

        const audio = new Audio(
            "data:audio/wav;base64," + data.audios[0]
        );

        await audio.play();

    } catch (error) {
        console.error("Voice error:", error);
        alert("Token booked, but voice announcement failed.");
    }
}

tokenForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    const customerName =
        document.getElementById("customerName").value.trim();

    const service =
        document.getElementById("service").value;

    const languageCode =
        document.getElementById("language").value;

    try {

        const response = await fetch(
            "http://localhost:8080/api/token",
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    customerName: customerName,
                    service: service
                })
            }
        );

        if (!response.ok) {
            throw new Error("Token booking failed");
        }

        const data = await response.json();

        // Display token details
        result.innerHTML = "";

        const heading = document.createElement("h3");
        heading.textContent = "Booking Successful!";

        const name = document.createElement("p");
        name.textContent = "Welcome, " + data.customerName + "!";

        const token = document.createElement("h2");
        token.textContent = "Your Token: " + data.tokenNumber;

        const serviceText = document.createElement("p");
        serviceText.textContent = "Service: " + data.service;

        const message = document.createElement("p");
        message.textContent = data.message || "";

        result.append(
            heading,
            name,
            token,
            serviceText,
            message
        );

        // Prepare announcement in selected language
        let announcement;

        if (languageCode === "te-IN") {

            announcement =
                `నమస్కారం ${data.customerName}. ` +
                `మీ టోకెన్ నంబర్ ${data.tokenNumber}. ` +
                `దయచేసి మీ వంతు కోసం వేచి ఉండండి.`;

        } else if (languageCode === "hi-IN") {

            announcement =
                `नमस्ते ${data.customerName}। ` +
                `आपका टोकन नंबर ${data.tokenNumber} है। ` +
                `कृपया अपनी बारी का इंतज़ार करें।`;

        } else {

            announcement =
                `Welcome ${data.customerName}. ` +
                `Your token number is ${data.tokenNumber}. ` +
                `Please wait for your turn.`;
        }

        // Generate voice in selected language
        await speakAnnouncement(announcement, languageCode);

    } catch (error) {

        result.textContent =
            "Unable to connect to backend. Please try again.";

        console.error(error);
    }
});
