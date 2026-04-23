$(document).ready(function () {
    // Inicjalizacja DataTables
    const table = $('#articlesTable').DataTable({
        order: [[0, 'asc']],
        language: { url: "/js/pl.json" },
        columnDefs: [
            { targets: [9, 10], visible: false, searchable: true } // ukryte ID sekcji i podsekcji
        ]
    });

    // Klikalny wiersz
    $('#articlesTable tbody').on('click', 'tr', function () {
        const data = table.row(this).data();
        const articleId = data[0];
        if (articleId) {
            window.location.href = '/admin/dashboard/articles/details/' + articleId;
        }
    });

    // Domyślne filtrowanie
    table.column(2).search($('#visibilityFilter').val()).draw();
    table.column(3).search($('#statusFilter').val()).draw();

    // Filtrowanie widoczności
    $('#visibilityFilter').on('change', function () {
        table.column(2).search($(this).val()).draw();
    });

    // Filtrowanie statusu
    $('#statusFilter').on('change', function () {
        table.column(3).search($(this).val()).draw();
    });

    // Filtrowanie sekcji -> podsekcja
    $('#sectionFilter').on('change', function () {
        const sectionId = $(this).val();
        const section = $(this).find(':selected');
        const subs = section.data('subsections');

        if (subs) {
            const subsArray = subs.split(',');
            $('#subsectionFilter').empty().append('<option value="">Wszystkie</option>');
            subsArray.forEach(s => {
                const [id, name] = s.split(':');
                $('#subsectionFilter').append(`<option value="${id}">${name}</option>`);
            });
            $('#subsectionFilter').prop('disabled', false);
        } else {
            $('#subsectionFilter').empty().append('<option value="">Wybierz sekcję najpierw</option>');
            $('#subsectionFilter').prop('disabled', true);
        }

        table.column(9).search(sectionId ? '^' + sectionId + '$' : '', true, false).draw();
        table.column(10).search('').draw();
    });

    $('#subsectionFilter').on('change', function () {
        const subId = $(this).val();
        table.column(10).search(subId ? '^' + subId + '$' : '', true, false).draw();
    });

    // Filtrowanie po datach
    $.fn.dataTable.ext.search.push(function(settings, data, dataIndex) {
        const publishedFrom = $('#publishedFrom').val();
        const publishedTo = $('#publishedTo').val();
        const updatedFrom = $('#updatedFrom').val();
        const updatedTo = $('#updatedTo').val();

        const publishedDate = data[6] === '—' ? null : new Date(data[6]);
        const updatedDate = data[7] === '—' ? null : new Date(data[7]);

        if (publishedFrom && publishedDate < new Date(publishedFrom)) return false;
        if (publishedTo && publishedDate > new Date(publishedTo)) return false;
        if (updatedFrom && updatedDate < new Date(updatedFrom)) return false;
        if (updatedTo && updatedDate > new Date(updatedTo)) return false;

        return true;
    });

    $('#publishedFrom, #publishedTo, #updatedFrom, #updatedTo').on('change', function () {
        table.draw();
    });
});