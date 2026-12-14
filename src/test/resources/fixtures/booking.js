// Selenium mounts this test-owned UI on the service's /ping page. The REST Assured token stays in Java.
const initialId = arguments[0];
const view = document.createElement('main');
document.body.replaceChildren(view);
document.title = 'Booking details';

function element(parent, tag, id, text) {
    const node = document.createElement(tag);
    if (id) node.id = id;
    if (text !== undefined) node.textContent = String(text);
    parent.append(node);
    return node;
}

const style = element(view, 'style');
style.textContent = `
    body { background: #f2f5f9; color: #162b43; font: 16px/1.4 system-ui, sans-serif; }
    main { max-width: 560px; margin: 24px auto; padding: 12px 24px 24px; background: white;
           border-radius: 10px; border-top: 5px solid #0b8778; }
    h1 { font-size: 24px; margin: 4px 0; }
    form, dl { display: grid; grid-template-columns: minmax(130px, 2fr) 3fr;
               gap: 12px; align-items: center; }
    input, button { font: inherit; padding: 6px 10px; }
    input { min-width: 0; }
    input[type=checkbox] { justify-self: start; }
    button { background: #08675d; color: white; border: 0; border-radius: 5px; cursor: pointer; }
    button:disabled { opacity: .6; }
    dd { margin: 0; font-weight: 600; }
    [data-state=error] { color: #982029; }
`;

const heading = element(view, 'h1', 'heading', 'Booking details');
const status = element(view, 'p', 'status');
status.setAttribute('role', 'status');
const panel = element(view, 'section', 'booking-panel');

function state(name, message) {
    status.dataset.state = name;
    status.textContent = message;
}

function showBooking(id, booking) {
    if (!Number.isSafeInteger(id) || id <= 0 || !booking || !booking.bookingdates ||
            typeof booking.depositpaid !== 'boolean') {
        throw new Error('Invalid booking response');
    }
    panel.replaceChildren();
    heading.textContent = 'Booking details';
    const list = element(panel, 'dl');
    for (const [label, field, value] of [
        ['Booking ID', 'booking-id', id],
        ['Guest', 'guest', booking.firstname + ' ' + booking.lastname],
        ['Total price', 'price', booking.totalprice],
        ['Deposit paid', 'deposit', booking.depositpaid ? 'Yes' : 'No'],
        ['Check-in', 'check-in', booking.bookingdates.checkin],
        ['Check-out', 'check-out', booking.bookingdates.checkout],
        ['Additional needs', 'needs', booking.additionalneeds]
    ]) {
        element(list, 'dt', null, label);
        element(list, 'dd', field, value);
    }
    const refresh = element(panel, 'button', 'refresh-booking', 'Refresh booking');
    refresh.addEventListener('click', () => loadBooking(id));
    state('loaded', 'Booking loaded');
}

// Only an explicit form submit writes data. Refresh always performs a fresh GET.
async function loadBooking(id, request) {
    const creating = request !== undefined;
    state('busy', creating ? 'Saving booking…' : 'Loading booking…');
    panel.querySelectorAll('button').forEach(button => { button.disabled = true; });
    try {
        const options = {
            headers: {Accept: 'application/json'},
            cache: 'no-store',
            credentials: 'omit',
            redirect: 'error'
        };
        if (creating) {
            options.method = 'POST';
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(request);
        }
        const response = await fetch(creating ? './booking' : './booking/' + encodeURIComponent(id), options);
        if (!response.ok) throw new Error('HTTP ' + response.status);
        const result = await response.json();
        if (creating) showBooking(result.bookingid, result.booking);
        else showBooking(id, result);
    } catch (error) {
        state('error', (creating ? 'Create' : 'Read') + ' failed (' + error.message + ')');
    }
}

function showForm() {
    heading.textContent = 'New booking';
    state('ready', 'Enter booking dates as YYYY-MM-DD.');
    const form = element(panel, 'form', 'booking-form');
    form.autocomplete = 'off';
    for (const [name, label, type] of [
        ['firstname', 'First name', 'text'],
        ['lastname', 'Last name', 'text'],
        ['totalprice', 'Total price', 'number'],
        ['depositpaid', 'Deposit paid', 'checkbox'],
        ['checkin', 'Check-in', 'text'],
        ['checkout', 'Check-out', 'text'],
        ['additionalneeds', 'Additional needs', 'text']
    ]) {
        element(form, 'label', null, label).htmlFor = name;
        const input = element(form, 'input', name);
        input.name = name;
        input.type = type;
        input.required = type !== 'checkbox' && name !== 'additionalneeds';
    }
    const submit = element(form, 'button', 'submit-booking', 'Create booking');
    submit.type = 'submit';
    form.addEventListener('submit', event => {
        event.preventDefault();
        if (submit.disabled) return;
        const fields = new FormData(form);
        loadBooking(null, {
            firstname: fields.get('firstname'),
            lastname: fields.get('lastname'),
            totalprice: Number(fields.get('totalprice')),
            depositpaid: fields.has('depositpaid'),
            bookingdates: {checkin: fields.get('checkin'), checkout: fields.get('checkout')},
            additionalneeds: fields.get('additionalneeds')
        });
    });
}

if (initialId == null) showForm();
else loadBooking(initialId);
