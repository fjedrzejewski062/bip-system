tinymce.init({
    selector: '#editor',
    plugins: 'lists link image table code fullscreen codesample media emoticons nonbreaking charmap',
    toolbar: 'undo redo | blocks | bold italic underline strikethrough | ' +
             'alignleft aligncenter alignright alignjustify | ' +
             'bullist numlist outdent indent | link image media table | ' +
             'blockquote codesample emoticons charmap nonbreaking | removeformat | code fullscreen',
    menubar: 'file edit insert view format table tools help',
    branding: false,
    height: 600,
    language: 'pl',

    /* ścieżki i baseURL */
    relative_urls: false,
    remove_script_host: false,
    document_base_url: window.location.origin + "/",

    /* formaty i style */
    block_formats: 'Akapit=p; Nagłówek 1=h1; Nagłówek 2=h2; Nagłówek 3=h3; ' +
                   'Nagłówek 4=h4; Nagłówek 5=h5; Nagłówek 6=h6; Cytat=blockquote; Kod=pre',
    style_formats: [
        { title: 'Akapit', block: 'p' },
        { title: 'Cytat', block: 'blockquote' },
        { title: 'Kod', block: 'pre' },
        { title: 'Nagłówki', items: [
            { title: 'Nagłówek 1', block: 'h1' },
            { title: 'Nagłówek 2', block: 'h2' },
            { title: 'Nagłówek 3', block: 'h3' },
            { title: 'Nagłówek 4', block: 'h4' },
            { title: 'Nagłówek 5', block: 'h5' },
            { title: 'Nagłówek 6', block: 'h6' }
        ]}
    ],
    nonbreaking_force_tab: true,

    /* tabele domyślnie: */
    table_default_attributes: { class: 'table table-bordered' },
    table_default_styles: { width: '100%' },

    /* upload obrazów (dostosowane do homepage) */
    images_upload_url: '/admin/dashboard/homepage/upload-image',
    automatic_uploads: true,
    file_picker_types: 'image media',

    image_dimensions: true,
    image_default_width: 0,
    image_default_height: 0,
    content_style: "img { max-width: 100%; height: auto; }",

    image_class_list: [
        { title: 'Responsywny (Bootstrap)', value: 'img-fluid' },
        { title: 'Brak klasy', value: '' }
    ],

    /* callback do wyboru pliku (używa tego samego endpointu co images_upload_url) */
    file_picker_callback: function (callback, value, meta) {
        const input = document.createElement('input');
        input.setAttribute('type', 'file');

        if (meta.filetype === 'image') {
            input.setAttribute('accept', 'image/*');
        } else if (meta.filetype === 'media') {
            input.setAttribute('accept', 'video/*,audio/*');
        }

        input.onchange = function () {
            const file = this.files[0];
            const formData = new FormData();
            formData.append('file', file);

            fetch('/admin/dashboard/homepage/upload-image', {
                method: 'POST',
                body: formData
            })
            .then(res => res.json())
            .then(data => {
                if (data && data.location) {
                    callback(data.location, { title: file.name });
                } else {
                    alert('❌ Błąd: serwer nie zwrócił poprawnego JSON { location: url }');
                }
            })
            .catch(() => alert('❌ Błąd podczas przesyłania pliku.'));
        };

        input.click();
    }
});