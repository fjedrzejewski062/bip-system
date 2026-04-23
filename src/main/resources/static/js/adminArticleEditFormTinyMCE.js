tinymce.init({
    selector: '#editor',

    plugins: 'lists link image table code fullscreen codesample media emoticons nonbreaking charmap textcolor fontfamily fontsize',

    toolbar: 'undo redo | styles | fontfamily fontsize | ' +
             'bold italic underline strikethrough | forecolor backcolor | ' +
             'alignleft aligncenter alignright alignjustify | ' +
             'bullist numlist outdent indent | link image media table | ' +
             'blockquote codesample emoticons charmap nonbreaking | ' +
             'removeformat | code fullscreen',

    menubar: 'file edit insert view format table tools help',
    branding: false,
    height: 500,
    language: 'pl',

    /* 🔑 Fix na złe ścieżki w edycji */
    relative_urls: false,
    remove_script_host: false,
    document_base_url: window.location.origin + "/",

    block_formats:
        'Akapit=p; Nagłówek 1=h1; Nagłówek 2=h2; Nagłówek 3=h3; ' +
        'Nagłówek 4=h4; Nagłówek 5=h5; Nagłówek 6=h6; Cytat=blockquote; Kod=pre',

    /* ✅ PEŁNA LISTA ROZMIARÓW – TinyMCE 6 */
    font_size_formats:
        '8px 9px 10px 11px 12px 14px 16px 18px 20px 22px 24px 26px 28px 36px 48px 72px',

    /* ✅ LISTA CZCIONEK */
    font_family_formats:
        'Domyślna=Arial,Helvetica,sans-serif;' +
        'Arial=Arial,Helvetica,sans-serif;' +
        'Calibri=Calibri,Arial,sans-serif;' +
        'Verdana=Verdana,Geneva,sans-serif;' +
        'Tahoma=Tahoma,Geneva,sans-serif;' +
        'Trebuchet MS=Trebuchet MS,Helvetica,sans-serif;' +
        'Segoe UI=Segoe UI,Arial,sans-serif;' +

        'Times New Roman=Times New Roman,Times,serif;' +
        'Georgia=Georgia,serif;' +
        'Garamond=Garamond,serif;' +

        'Courier New=Courier New,Courier,monospace;' +
        'Consolas=Consolas,monospace;' +
        'Lucida Console=Lucida Console,monospace',

    /* 🎨 ROZSZERZONA PALETA KOLORÓW */
    color_map: [
        '#000000', 'Czarny',
        '#262626', 'Ciemnoszary',
        '#595959', 'Szary',
        '#7F7F7F', 'Jasnoszary',
        '#BFBFBF', 'Bardzo jasny szary',
        '#FFFFFF', 'Biały',

        '#980000', 'Ciemna czerwień',
        '#FF0000', 'Czerwony',
        '#FF9900', 'Pomarańczowy',
        '#FFFF00', 'Żółty',
        '#00FF00', 'Zielony',
        '#00FFFF', 'Turkusowy',
        '#4A86E8', 'Niebieski',
        '#0000FF', 'Granatowy',
        '#9900FF', 'Fioletowy',

        '#F4CCCC', 'Jasna czerwień',
        '#FCE5CD', 'Jasny pomarańcz',
        '#FFF2CC', 'Jasny żółty',
        '#D9EAD3', 'Jasna zieleń',
        '#D0E0E3', 'Jasny turkus',
        '#CFE2F3', 'Jasny niebieski',
        '#D9D2E9', 'Jasny fiolet',

        '#E06666', 'Czerwień pastelowa',
        '#F6B26B', 'Pomarańcz pastelowy',
        '#FFD966', 'Żółty pastelowy',
        '#93C47D', 'Zieleń pastelowa',
        '#76A5AF', 'Turkus pastelowy',
        '#6D9EEB', 'Niebieski pastelowy',
        '#8E7CC3', 'Fiolet pastelowy'
    ],

    color_cols: 8,

    style_formats: [
        { title: 'Akapit', block: 'p' },
        { title: 'Cytat', block: 'blockquote' },
        { title: 'Kod', block: 'pre' },
        {
            title: 'Nagłówki',
            items: [
                { title: 'Nagłówek 1', block: 'h1' },
                { title: 'Nagłówek 2', block: 'h2' },
                { title: 'Nagłówek 3', block: 'h3' },
                { title: 'Nagłówek 4', block: 'h4' },
                { title: 'Nagłówek 5', block: 'h5' },
                { title: 'Nagłówek 6', block: 'h6' }
            ]
        }
    ],

    nonbreaking_force_tab: true,

    table_default_attributes: { class: 'table table-bordered' },
    table_default_styles: { width: '100%' },

    images_upload_url: '/admin/dashboard/articles/upload-image',
    automatic_uploads: true,
    file_picker_types: 'image media',

    image_dimensions: true,
    image_default_width: 0,
    image_default_height: 0,

    content_style: 'img { max-width: 100%; height: auto; }',

    image_class_list: [
        { title: 'Responsywny (Bootstrap)', value: 'img-fluid' },
        { title: 'Brak klasy', value: '' }
    ],

    file_picker_callback: function (callback, value, meta) {
        const input = document.createElement('input');
        input.type = 'file';

        if (meta.filetype === 'image') {
            input.accept = 'image/*';
        } else if (meta.filetype === 'media') {
            input.accept = 'video/*,audio/*';
        }

        input.onchange = function () {
            const file = this.files[0];
            const formData = new FormData();
            formData.append('file', file);

            fetch('/admin/dashboard/articles/upload-image', {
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
