(() => {

    /* ==========================================================
       1. FIELD CONFIGURATION HELPERS
       ========================================================== */

    const field = (key, label, kind = 'text', options = {}) => ({
        key,
        label,
        kind,
        ...options
    });

    const id = (key, label) => field(key, label, 'id');

    const date = field('createdAt', 'Created at', 'date', {
        showInTable: false
    });


    /* ==========================================================
       2. MASTER MODULE CONFIGURATIONS
       ========================================================== */

    const modules = {

        /* ======================================================
           2.1 USER MASTER TABLE
           ====================================================== */

        users: {

            key: 'users',

            title: 'Users',

            singular: 'user',

            table: 'users',

            description: 'Manage user records in the shared database.',

            fields: [

                id('userId', 'User ID'),

                field('name', 'Name', 'text', {
                    required: true,
                    maxLength: 100
                }),

                field('email', 'Email', 'email', {
                    required: true,
                    maxLength: 100
                }),

                field('addressId', 'Address ID', 'select', {
                    lookup: 'addresses',
                    showInTable: false
                }),

                field('balance', 'Wallet balance', 'money', {
                    readOnly: true
                }),

                date

            ]

        },


        /* ======================================================
           2.2 VENDOR MASTER TABLE
           ====================================================== */

        vendors: {

            key: 'vendors',

            title: 'Vendors',

            singular: 'vendor',

            table: 'vendors',

            description: 'Manage vendor contact details, gold quantity and prices.',

            fields: [

                id('vendorId', 'Vendor ID'),

                field('vendorName', 'Vendor name', 'text', {
                    required: true,
                    maxLength: 100
                }),

                field('description', 'Description', 'textarea', {
                    maxLength: 16000
                }),

                field('contactPersonName', 'Contact person', 'text', {
                    maxLength: 100
                }),

                field('contactEmail', 'Contact email', 'email', {
                    maxLength: 100
                }),

                field('contactPhone', 'Contact phone', 'text', {
                    maxLength: 20
                }),

                field('websiteUrl', 'Website URL', 'url', {
                    maxLength: 255
                }),

                field('totalGoldQuantity', 'Gold quantity (g)', 'number', {
                    required: true,
                    defaultValue: '0.00'
                }),

                field('currentGoldPrice', 'Gold price (₹)', 'money', {
                    required: true
                }),

                date

            ]

        },


        /* ======================================================
           2.3 VENDOR BRANCH MASTER TABLE
           ====================================================== */

        branches: {

            key: 'branches',

            title: 'Vendor Branches',

            singular: 'vendor branch',

            table: 'vendor_branches',

            description: 'Manage branches, linked vendors, addresses and gold inventory.',

            fields: [

                id('branchId', 'Branch ID'),

                field('vendorId', 'Vendor ID', 'select', {
                    required: true,
                    lookup: 'vendors',
                    showInTable: false
                }),

                field('vendorName', 'Vendor name', 'text', {
                    readOnly: true
                }),

                field('addressId', 'Address ID', 'select', {
                    required: true,
                    lookup: 'addresses',
                    showInTable: false
                }),

                field('addressLabel', 'Address', 'text', {
                    readOnly: true
                }),

                field('quantity', 'Gold quantity (g)', 'number', {
                    required: true,
                    defaultValue: '0.00'
                }),

                date

            ]

        }

    };


    /* ==========================================================
       3. IDENTIFY THE SELECTED MODULE
       ========================================================== */

    const module = modules[document.body.dataset.module];


    /* ==========================================================
       4. INITIALIZE THE SELECTED MASTER TABLE
       ========================================================== */

    if (module) {

        /* Initialize the Vault module */

        window.Vault.init(module);

    }

})();
