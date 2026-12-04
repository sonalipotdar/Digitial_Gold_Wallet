window.Vault = (() => {

    // ================= DOM AND ICON REFERENCES =================

    const $ = id => document.getElementById(id);
    const icons = window.VAULT_ICONS;


    // ================= STATE VARIABLES =================

    let m;
    let data;
    let current = 0;
    let mode;
    let selected;
    let seq = 0;
    let dialogSeq = 0;
    let initialized = false;
    let toastTimer;


    // ================= UTILITY FUNCTIONS =================

    const text = (tag, content, cls) => {

        const e = document.createElement(tag);

        e.textContent = content ?? '';

        if (cls) {
            e.className = cls;
        }

        return e;
    };


    // Get Primary Key Field

    const idField = () => m.fields[0].key;

    const tableFields = () => m.fields.filter(f => f.showInTable !== false);


    // ================= API CONFIGURATION =================

    const api = window.VAULT_ADAPTER || {

        // Common API Request

        async request(url, opts) {

            const r = await fetch(url, opts);
            const body = await r.text();
            let json;
            try { json = JSON.parse(body); } catch { json = {}; }

            if (!r.ok) {
                throw Error(json.message || json.detail || `Request failed (${r.status}).`);
            }

            return json;
        },


        // Fetch Paginated Records

        page(key, page, size) {

            return this.request(
                `/api/modules/${key}?` +
                new URLSearchParams({
                    page,
                    size,
                })
            );
        },


        // Fetch Foreign Key Dropdown Options

        options(key) {

            return this.request(`/api/lookups/${key}`);
        },


        // Create or Update Record

        save(key, id, values) {

            return this.request(
                `/api/modules/${key}${id == null ? '' : '/' + id}`,

                {
                    method: id == null ? 'POST' : 'PUT',

                    headers: {
                        'Content-Type': 'application/json'
                    },

                    body: JSON.stringify(values)
                }
            );
        }

    };


    // ================= DATA FORMATTING =================

    function format(f, v) {

        if (v == null || v === '') {
            return '—';
        }


        // Currency Formatting

        if (f.kind === 'money') {

            return '₹' + Number(v).toLocaleString('en-IN', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }


        // Number Formatting

        if (f.kind === 'number') {

            return Number(v).toLocaleString('en-IN', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            });
        }


        // Date Formatting

        if (f.kind === 'date') {

            return String(v)
                .replace('T', ' ')
                .slice(0, 19);
        }

        return String(v);
    }


    // ================= TOAST NOTIFICATION =================

    function toast(message, error = false) {

        const e = $('toast');

        e.textContent = message;
        e.className = error ? 'error' : '';
        e.hidden = false;

        clearTimeout(toastTimer);

        toastTimer = setTimeout(() => {
            e.hidden = true;
        }, 3500);
    }


    // ================= DYNAMIC BUTTON CREATION =================

    function button(label, icon, cls, fn) {

        const b = document.createElement('button');

        b.type = 'button';
        b.className = cls;
        b.innerHTML = icons[icon];

        b.append(document.createTextNode(label));

        b.addEventListener('click', fn);

        return b;
    }


    // ================= MODULE INITIALIZATION =================

    function init(module) {

        m = module;
        current = 0;
        data = null;


        // Reset Page Size

        $('pageSize').value = '10';


        // Set Module Information

        $('moduleTitle').textContent = m.title;

        $('moduleDescription').textContent = m.description;


        // SAME USERS ICON FOR ALL FIVE MEMBERS

        $('headingIcon').innerHTML = icons.users;


        // Set Add Button Label

        $('addLabel').textContent = 'Add ' + m.singular;


        // Set Database Table Name

        $('tableName').textContent = 'Table: ' + m.table;


        // Set Database Connection Information

        $('sourceNote').textContent = window.VAULT_ADAPTER

            ? 'Preview data · Changes stay in this browser session.'

            : 'Records are loaded directly from the existing MySQL database.';


        // Generate Dynamic Table Headers

        const head = $('tableHead');

        head.replaceChildren(

            ...tableFields().map(f => text('th', f.label)),

            text('th', 'Actions')
        );


        // ================= EVENT LISTENERS =================

        if (!initialized) {

            initialized = true;


            // Page Size Change

            $('pageSize').addEventListener('change', () => {
                load(0);
            });


            // Add Record

            $('addRecord').addEventListener('click', () => {
                open('add');
            });


            // Close Dialog

            $('closeDialog').addEventListener('click', close);


            // Cancel Dialog

            $('cancelDialog').addEventListener('click', close);


            // Submit Form

            $('recordForm').addEventListener('submit', save);


            // Dialog Close Event

            $('recordDialog').addEventListener('close', () => {
                dialogSeq++;
            });

        }


        // Load First Page

        load(0);
    }


    // ================= LOAD DATABASE RECORDS =================

    async function load(page) {

        const token = ++seq;

        const module = m;

        const size = Number($('pageSize').value);

        // Loading State

        empty('Loading records…');

        $('pagination').replaceChildren();

        $('range').textContent = 'Loading…';

        $('total').textContent = '— records';


        try {

            const result = await api.page(
                module.key,
                page,
                size,
            );


            // Ignore Outdated Requests

            if (token !== seq) {
                return;
            }


            if (result.totalPages > 0 && page >= result.totalPages) {
                return load(result.totalPages - 1);
            }
            data = result;

            current = result.page;


            // Render Records

            render();

        } catch (e) {

            if (token !== seq) {
                return;
            }

            empty(e.message, true);

            $('range').textContent = 'Unable to load records';

        }

    }


    // ================= EMPTY TABLE STATE =================

    function empty(message, error = false) {

        const tr = document.createElement('tr');

        const td = text(
            'td',
            message,
            'empty' + (error ? ' error' : '')
        );

        td.colSpan = tableFields().length + 1;

        tr.append(td);

        $('tableBody').replaceChildren(tr);
    }


    // ================= RENDER TABLE RECORDS =================

    function render() {

        const tbody = $('tableBody');

        tbody.replaceChildren();


        // No Records Found

        if (!data.rows.length) {

            empty(
                'No records found. Add a record to get started.'
            );

        }


        // Generate Table Rows

        for (const row of data.rows) {

            const tr = document.createElement('tr');


            // Generate Table Columns

            for (const f of tableFields()) {

                const value = format(f, row[f.key]);

                const td = text(

                    'td',

                    value,

                    f.kind === 'id'
                        ? 'id-cell'

                        : f.kind === 'money'
                            ? 'money-cell'

                            : f.key === 'name' ||
                            f.key === 'vendorName'
                                ? 'name-cell'
                                : ''
                );

                td.title = value;

                tr.append(td);

            }


            // ================= ACTION BUTTONS =================

            const td = document.createElement('td');

            const a = document.createElement('div');

            a.className = 'actions';


            // View Button and Edit Button

            a.append(

                button(
                    'View',
                    'eye',
                    'action',
                    () => open('view', row)
                ),

                button(
                    'Edit',
                    'edit',
                    'action edit',
                    () => open('edit', row)
                )

            );

            td.append(a);

            tr.append(td);

            tbody.append(tr);

        }


        // ================= TOTAL RECORD COUNT =================

        $('total').textContent = data.total + ' records';


        // Display Current Record Range

        $('range').textContent = data.total

            ? `Showing ${data.page * data.size + 1}–${Math.min(
                (data.page + 1) * data.size,
                data.total
            )} of ${data.total} records`

            : 'Showing 0 records';


        // ================= PAGINATION =================

        const nav = $('pagination');

        nav.replaceChildren();

        const n = data.totalPages;

        if (!n) {
            return;
        }


        // Previous Page Button

        const prev = button(

            '',
            'left',
            'page-btn',

            () => load(current - 1)

        );

        prev.disabled = current === 0;

        prev.setAttribute('aria-label', 'Previous page');

        nav.append(prev);


        // Generate Page Numbers

        const pages = [

            ...new Set([

                0,
                n - 1,
                current - 2,
                current - 1,
                current,
                current + 1,
                current + 2

            ].filter(x => x >= 0 && x < n))

        ].sort((a, b) => a - b);


        let last = -1;


        // Render Page Number Buttons

        for (const p of pages) {

            if (last >= 0 && p > last + 1) {

                nav.append(
                    text('span', '…', 'ellipsis')
                );

            }


            const b = text('button', p + 1, 'page-btn');

            b.type = 'button';

            b.setAttribute('aria-label', `Page ${p + 1}`);


            // Highlight Current Page

            if (p === current) {

                b.setAttribute('aria-current', 'page');

            }


            // Navigate to Selected Page

            b.addEventListener('click', () => {
                load(p);
            });


            nav.append(b);

            last = p;

        }


        // Next Page Button

        const next = button(

            '',
            'right',
            'page-btn',

            () => load(current + 1)

        );

        next.disabled = current >= n - 1;

        next.setAttribute('aria-label', 'Next page');

        nav.append(next);

    }


    // ================= CLOSE POPUP DIALOG =================

    function close() {

        dialogSeq++;

        $('recordDialog').close();

    }


    // ================= OPEN POPUP DIALOG =================

    async function open(action, row) {

        const token = ++dialogSeq;

        mode = action;

        selected = row || null;


        // Reset Form Errors

        $('formError').hidden = true;


        // Set Dialog Title

        $('dialogTitle').textContent = (

            action === 'add'
                ? 'Add new '

                : action === 'edit'
                    ? 'Edit '
                    : 'View '

        ) + m.singular;


        // Set Dialog Description

        $('dialogSubtitle').textContent =

            action === 'view'

                ? 'Record details from ' + m.table + '.'

                : action === 'add'

                    ? 'Enter the details below to create a record.'

                    : 'Update the editable record details.';


        // Configure Dialog Buttons

        $('cancelDialog').textContent =

            action === 'view' ? 'Close' : 'Cancel';


        $('saveRecord').hidden = action === 'view';

        $('saveRecord').disabled = true;


        // Reset Form Fields

        const fields = $('formFields');

        fields.replaceChildren();


        // Display Popup

        if (!$('recordDialog').open) {

            $('recordDialog').showModal();

        }


        // ================= SELECT ACTIVE FIELDS =================

        const active = m.fields.filter(

            f => action === 'view' ||
                (!f.readOnly && !['id', 'date'].includes(f.kind))

        );


        // ================= GENERATE FORM FIELDS =================

        for (const f of active) {

            const wrap = document.createElement('div');

            wrap.className = 'field' +

                (f.kind === 'textarea' ? ' full' : '');


            // Create Field Label

            const lab = text('label', f.label);

            wrap.append(lab);


            // View Mode - Read Only

            if (action === 'view') {

                wrap.append(

                    text(
                        'div',
                        format(f, row[f.key]),
                        'detail'
                    )

                );

                fields.append(wrap);

                continue;

            }


            // Create Input Control

            let control;

            const value = row
                ? row[f.key]
                : f.defaultValue;


            // Dropdown Field

            if (f.kind === 'select') {

                control = document.createElement('select');

                control.append(

                    new Option(
                        'No ' + f.label.toLowerCase(),
                        ''
                    )

                );

                control.disabled = true;

            }


            // Textarea Field

            else if (f.kind === 'textarea') {

                control = document.createElement('textarea');

                control.rows = 3;

            }


            // Normal Input Field

            else {

                control = document.createElement('input');

                control.type = {

                    money: 'number',
                    number: 'number',
                    email: 'email',
                    url: 'url'

                }[f.kind] || 'text';


                // Numeric Input Restrictions

                if (['money', 'number'].includes(f.kind)) {

                    control.step = '0.01';

                    control.min = '0';

                    control.max = '9999999999999999.99';

                }

            }


            // ================= INPUT ATTRIBUTES =================

            control.id = 'field-' + f.key;

            control.name = f.key;

            control.required = f.required;


            // Maximum Input Length

            if (f.maxLength && f.kind !== 'select') {

                control.maxLength = f.maxLength;

            }


            // Connect Label with Input

            lab.htmlFor = control.id;


            // Required Field Indicator

            if (f.required) {

                lab.append(
                    text('span', ' *')
                );

            }


            // Set Default or Existing Value

            if (f.kind !== 'select') {

                control.value = value ?? '';

            }


            // Append Field to Form

            wrap.append(control);

            fields.append(wrap);

        }


        // Stop Here for View Mode

        if (action === 'view') {

            return;

        }


        // ================= LOAD FOREIGN KEY OPTIONS =================

        try {

            await Promise.all(

                active

                    .filter(f => f.kind === 'select')

                    .map(async f => {

                        const opts = await api.options(f.lookup);


                        // Ignore Outdated Dialog Requests

                        if (token !== dialogSeq) {

                            return;

                        }


                        const c = $('field-' + f.key);


                        // Add Dropdown Options

                        for (const o of opts) {

                            c.append(

                                new Option(

                                    `#${o.id} · ${o.label}`,

                                    String(o.id)

                                )

                            );

                        }


                        // Select Existing Value

                        c.value = String(row?.[f.key] ?? '');


                        // Enable Dropdown

                        c.disabled = false;

                    })

            );


            // Enable Save Button

            if (token === dialogSeq) {

                $('saveRecord').disabled = false;

            }

        } catch (e) {

            if (token === dialogSeq) {

                $('formError').textContent =

                    'Could not load linked records: ' + e.message;


                $('formError').hidden = false;

            }

        }

    }


    // ================= SAVE OR UPDATE RECORD =================

    async function save(event) {

        // Prevent Default Form Submission

        event.preventDefault();


        // Do Not Save in View Mode

        if (mode === 'view') {

            return;

        }


        const token = dialogSeq;

        const module = m;

        const id = selected?.[idField()] ?? null;


        // Convert Form Data to JavaScript Object

        const values = Object.fromEntries(

            new FormData($('recordForm')).entries()

        );


        // Normalize blank optional fields and foreign-key IDs
        for (const f of m.fields) {
            if (!(f.key in values)) continue;
            if (values[f.key] === '') values[f.key] = null;
            else if (f.kind === 'select') values[f.key] = Number(values[f.key]);
        }

        // Disable Save Button During Request

        $('saveRecord').disabled = true;

        $('formError').hidden = true;


        try {

            // Send POST or PUT Request

            const result = await api.save(
                module.key,
                id,
                values
            );


            // Ignore Outdated Dialog Requests

            if (token !== dialogSeq) {

                return;

            }


            // Close Dialog

            close();


            // Display Success Notification

            toast(result.message);


            // Reload Table Records
            load(

                id == null

                    ? 0

                    : current

            );

        } catch (e) {

            if (token !== dialogSeq) {

                return;

            }


            // Display Error Message

            $('formError').textContent = e.message;

            $('formError').hidden = false;


            // Re-enable Save Button

            $('saveRecord').disabled = false;

        }

    }


    // ================= PUBLIC METHODS =================

    return {
        init
    };

})();
