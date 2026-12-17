"use strict";

const bookingMoney = new Intl.NumberFormat("en-IN", {
    style: "currency", currency: "INR", maximumFractionDigits: 0
});
const bookingDate = new Intl.DateTimeFormat("en-IN", {
    dateStyle: "medium", timeStyle: "short", timeZone: "Asia/Kolkata"
});
const bookingMessage = document.getElementById("booking-message");

function renderState(element, state) {
    const labels = { HELD: "Held", CONFIRMED: "Confirmed", CANCELLED: "Cancelled", EXPIRED: "Expired" };
    element.textContent = labels[state] ?? state;
    element.dataset.state = state;
}

function bookingCard(booking, customerId) {
    const link = document.createElement("a");
    link.className = "ticket ticket-row";
    link.href = BookingApi.href(booking.ref, customerId);

    const description = document.createElement("div");
    const title = document.createElement("strong");
    const date = document.createElement("p");
    const reference = document.createElement("p");
    title.textContent = "Screening #" + booking.showId;
    date.textContent = bookingDate.format(booking.createdAt) + " IST";
    reference.className = "ticket-ref";
    reference.textContent = booking.ref;
    description.append(title, date, reference);

    const state = document.createElement("span");
    state.className = "state-pill";
    renderState(state, booking.state);
    link.append(description, state);
    return link;
}

function initBookingList() {
    const form = document.getElementById("customer-picker");
    const input = document.getElementById("lookup-customer");
    const list = document.getElementById("booking-list");
    const params = new URLSearchParams(window.location.search);
    input.value = params.get("customerId") || BookingApi.customerId();
    let requestNumber = 0;

    async function loadList() {
        const customerId = input.value;
        if (!BookingApi.validCustomerId(customerId)) return;
        const request = ++requestNumber;
        BookingApi.rememberCustomer(customerId);
        list.replaceChildren();
        bookingMessage.textContent = "Loading bookings…";
        try {
            const bookings = await BookingApi.request("/bms/booking?customerId=" + encodeURIComponent(customerId));
            if (request !== requestNumber) return;
            for (const booking of bookings) {
                list.append(bookingCard(booking, customerId));
            }
            bookingMessage.textContent = bookings.length ? "" : "This customer has no bookings.";
        } catch (error) {
            if (request === requestNumber) bookingMessage.textContent = error.message;
        }
    }

    form.addEventListener("submit", (event) => {
        event.preventDefault();
        if (!BookingApi.validCustomerId(input.value)) return;
        const url = new URL(window.location.href);
        url.searchParams.set("customerId", input.value);
        history.replaceState(null, "", url);
        void loadList();
    });
    void loadList();
}

function initBookingDetails() {
    const params = new URLSearchParams(window.location.search);
    const ref = params.get("ref");
    const customerId = params.get("customerId") || BookingApi.customerId();
    const path = "/bms/booking/" + encodeURIComponent(ref);
    const receipt = document.getElementById("booking-details");
    const confirmButton = document.getElementById("confirm-ticket");
    const cancel = document.getElementById("cancel-ticket");
    const note = document.getElementById("ticket-action-note");
    const actions = document.getElementById("ticket-actions");
    if (!ref || !BookingApi.validCustomerId(customerId)) {
        bookingMessage.textContent = "Open a booking from My bookings.";
        return;
    }
    const ownerQuery = "?customerId=" + encodeURIComponent(customerId);
    document.getElementById("back-to-bookings").href = "./bookings.html" + ownerQuery;

    function render(booking) {
        document.getElementById("ticket-ref").textContent = booking.ref;
        renderState(document.getElementById("ticket-state"), booking.state);
        document.getElementById("ticket-show").textContent = "#" + booking.showId;
        const held = booking.state === "HELD";
        const confirmed = booking.state === "CONFIRMED";
        const expired = booking.state === "EXPIRED";
        document.getElementById("ticket-expiry-row").hidden = !held;
        document.getElementById("ticket-expiry").textContent = held
            ? bookingDate.format(booking.expiresAt) + " IST" : "";

        const rows = document.getElementById("ticket-seats");
        rows.replaceChildren();
        for (const seat of booking.seats) {
            const row = document.createElement("tr");
            const label = document.createElement("td");
            const price = document.createElement("td");
            label.textContent = seat.label;
            price.textContent = bookingMoney.format(seat.priceRupees);
            row.append(label, price);
            rows.append(row);
        }
        document.getElementById("ticket-total").textContent = bookingMoney.format(booking.totalRupees);

        confirmButton.hidden = !held;
        cancel.hidden = !(held || confirmed || expired);
        cancel.textContent = held ? "Cancel hold" : confirmed ? "Cancel booking" : "Clear expired hold";
        note.textContent = held ? "Confirm this booking to book the selected seats."
            : expired ? "This hold has expired and cannot be confirmed. Select seats again to create a new hold."
                : "";
        actions.hidden = !held && !confirmed && !expired;
        receipt.hidden = false;
    }

    async function loadDetails() {
        bookingMessage.textContent = "Loading booking…";
        try {
            render(await BookingApi.request(path + ownerQuery));
            bookingMessage.textContent = "";
        } catch (error) {
            receipt.hidden = true;
            bookingMessage.textContent = error.status === 404 ? "Booking not found for this customer." : error.message;
        }
    }

    function setActionButtonsDisabled(disabled) {
        confirmButton.disabled = disabled;
        cancel.disabled = disabled;
    }

    confirmButton.addEventListener("click", async () => {
        if (!window.confirm("Confirm this booking and book the selected seats?")) return;
        setActionButtonsDisabled(true);
        try {
            await BookingApi.request(path + "/confirm", { customerId: Number(customerId) });
            await loadDetails();
        } catch (error) {
            bookingMessage.textContent = error.message;
        } finally {
            setActionButtonsDisabled(false);
        }
    });

    cancel.addEventListener("click", async () => {
        if (!window.confirm("Cancel this booking and release its seats?")) return;
        setActionButtonsDisabled(true);
        try {
            await BookingApi.request(path + "/cancel", { customerId: Number(customerId) });
            await loadDetails();
        } catch (error) {
            bookingMessage.textContent = error.message;
        } finally {
            setActionButtonsDisabled(false);
        }
    });
    void loadDetails();
}

if (document.body.dataset.bookingPage === "list") initBookingList();
else initBookingDetails();
