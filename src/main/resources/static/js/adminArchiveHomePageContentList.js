document.addEventListener("DOMContentLoaded", function () {
    const table = $('#archiveTable').DataTable({
        order: [[2, 'desc']], // sortuj po dacie wersji
        lengthMenu: [10, 25, 50, 100],
        language: { url: "/js/pl.json" }
    });

    // 🧹 Usuń duplikaty użytkowników w filtrze
    const seen = new Set();
    $('#userFilter option').each(function () {
        const text = $(this).text();
        if (seen.has(text) && text !== 'Wszyscy' && text !== '-') {
            $(this).remove();
        } else {
            seen.add(text);
        }
    });

    // 🔍 Filtrowanie po użytkowniku
    $('#userFilter').on('change', function () {
        const val = this.value;
        table.column(3).search(val ? '^' + val + '$' : '', true, false).draw();
    });

    // Klikalne wiersze (poza linkami)
    $('#archiveTable tbody').on('click', 'tr.clickable-row', function (e) {
        if (!$(e.target).closest('a').length) {
            const id = $(this).data('id');
            if (id) {
                window.location.href = '/admin/dashboard/archive/homepagecontent/details/' + id;
            }
        }
    });
});