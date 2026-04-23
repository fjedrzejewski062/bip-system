$(document).ready(function () {
    // Rejestracja formatu daty
    $.fn.dataTable.moment('YYYY-MM-DD HH:mm:ss');

    const table = $('#logsTable').DataTable({
        order: [[1, 'desc']], // sortowanie po kolumnie "Czas"
        lengthMenu: [10, 25, 50, 100],
        language: {
            url: "/js/pl.json"
        }
    });

    // 🔹 Filtracja po encjach (kolumna 4)
    $('#entityFilter').on('change', function() {
        const val = $(this).val();
        table.column(4).search(val ? '^' + val + '$' : '', true, false).draw();
    });

    // 🔹 Filtracja po użytkownikach (kolumna 2)
    $('#userFilter').on('change', function() {
        const val = $(this).val();
        table.column(2).search(val ? '^' + val + '$' : '', true, false).draw();
    });

    // 🔹 Klikalne wiersze (z wyjątkiem kliknięcia w link)
    $('#logsTable tbody').on('click', 'tr.clickable-row', function(e) {
        // Nie aktywuj kliknięcia wiersza, jeśli kliknięto link (<a>)
        if (!$(e.target).closest('a').length) {
            const id = $(this).data('id');
            if (id) {
                window.location.href = '/admin/dashboard/logs/details/' + id;
            }
        }
    });
});