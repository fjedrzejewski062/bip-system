$(document).ready(function () {
    const table = $('#subsectionsTable').DataTable({
        // sortowanie: sekcja -> podsekcja -> data utworzenia
        order: [[1, 'asc'], [0, 'asc'], [6, 'desc']],
        columnDefs: [
            { targets: [0, 1], visible: false } // ukrywamy kolumny techniczne
        ],
        language: {
            url: "/js/pl.json"
        }
    });

    // Filtrowanie po sekcji nadrzędnej (kolumna 4)
    $('#sectionFilter').on('change', function () {
        const selected = $(this).val();
        table.column(4).search(selected).draw();
    });

    // Klikalny wiersz
    $('#subsectionsTable tbody').on('click', 'tr', function () {
        const href = $(this).data('href');
        if (href) {
            window.location.href = href;
        }
    });
});