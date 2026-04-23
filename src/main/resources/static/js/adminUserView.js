$(document).ready(function () {
    var table = $('#usersTable').DataTable({
        order: [[0, 'asc']],
        paging: true,
        searching: true,
        ordering: true,
        info: true,
        pageLength: 10,
        lengthMenu: [5, 10, 25, 50, 100],
        language: {
            url: "/js/pl.json"
        }
    });

    // ustaw domyślne wartości w selectach
    $('#bannedFilter').val("false");
    $('#deletedFilter').val("false");

    // ustaw domyślne filtrowanie
    table.column(8).search("false").draw(); // banned → kolumna nr 8
    table.column(9).search("false").draw(); // deleted → kolumna nr 9

    // filtrowanie role (kolumna nr 5)
    $('#roleFilter').on('change', function () {
        table.column(5).search($(this).val()).draw();
    });

    // filtrowanie banned (kolumna nr 8)
    $('#bannedFilter').on('change', function () {
        table.column(8).search($(this).val()).draw();
    });

    // filtrowanie deleted (kolumna nr 9)
    $('#deletedFilter').on('change', function () {
        table.column(9).search($(this).val()).draw();
    });

    // kliknięcie w wiersz przenosi do szczegółów
    document.querySelectorAll("#usersTable tbody tr").forEach(row => {
        row.addEventListener("click", () => {
            window.location.href = row.dataset.href;
        });
    });
});