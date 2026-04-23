$(document).ready(function () {
    // rejestracja formatu daty dla DataTables
    $.fn.dataTable.moment('YYYY-MM-DD HH:mm');

    $('#sectionsTable').DataTable({
        order: [[0, 'asc']], // sortuj po sortOrder
        columnDefs: [
            { targets: 0, visible: false, searchable: false } // ukryj kolumnę sortOrder
        ],
        language: {
            url: "/js/pl.json"
        }
    });
});

    document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll("#sectionsTable tbody tr").forEach(row => {
        row.addEventListener("click", () => {
            window.location.href = row.dataset.href;
        });
    });
});