$(document).ready(function () {
    const table = $('#articlesTable').DataTable({
        order: [[0, 'asc']],
        language: { url: "/js/pl.json" }
    });

    // Domyślne filtrowanie
    table.column(1).search($('#visibilityFilter').val()).draw();
    table.column(2).search($('#statusFilter').val()).draw();

    // Obsługa filtrów
    $('#visibilityFilter').on('change', function () {
        table.column(1).search($(this).val()).draw();
    });
    $('#statusFilter').on('change', function () {
        table.column(2).search($(this).val()).draw();
    });

    // Klikalny wiersz
    $('#articlesTable tbody').on('click', 'tr', function () {
        const href = $(this).data('href');
        if (href) window.location.href = href;
    });
});