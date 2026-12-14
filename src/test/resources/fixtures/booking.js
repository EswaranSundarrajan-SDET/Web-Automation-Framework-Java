// This test view uses the service origin in the current browser tab. It changes only the local DOM.
const bookingId = arguments[0];
const view = document.createElement('main');
document.body.replaceChildren(view);
document.title = 'Booking details';

function field(tag, id, value) {
    const element = document.createElement(tag);
    element.id = id;
    element.textContent = String(value);
    view.append(element);
    return element;
}

field('h1', 'heading', 'Booking details');
const status = field('p', 'status', 'Loading');
fetch('./booking/' + encodeURIComponent(bookingId), {
    headers: {Accept: 'application/json'},
    cache: 'no-store'
}).then(response => {
    if (!response.ok) throw new Error('HTTP ' + response.status);
    return response.json();
}).then(booking => {
    field('p', 'booking-id', bookingId);
    field('h2', 'guest', booking.firstname + ' ' + booking.lastname);
    field('p', 'price', booking.totalprice);
    field('p', 'check-in', booking.bookingdates.checkin);
    field('p', 'check-out', booking.bookingdates.checkout);
    status.textContent = 'Loaded';
}).catch(error => {
    status.textContent = 'Booking unavailable (' + error.message + ')';
});
