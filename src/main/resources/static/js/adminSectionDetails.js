$(document).ready(function () {
    $('#subsectionsTable').DataTable({
        order: [[1, 'asc'], [0, 'asc'], [6, 'desc']], // sortowanie sekcja -> podsekcja -> utworzone
        columnDefs: [
            { targets: [0, 1], visible: false } // ukrywamy kolumny techniczne
        ],
        language: {
            url: "/js/pl.json"
        }
    });

    // Klikalny wiersz
    $('#subsectionsTable tbody').on('click', 'tr', function () {
        const href = $(this).data('href');
        if (href) {
            window.location.href = href;
        }
    });
});