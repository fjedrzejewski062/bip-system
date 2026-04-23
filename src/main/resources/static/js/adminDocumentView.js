$(document).ready(function () {

    const table = $('#documentsTable').DataTable({
        order: [[0, 'asc']],
        language: { url: "/js/pl.json" },
        columnDefs: [
            // ukryte kolumny do filtrowania
            { targets: [7, 8, 9, 10], visible: false, searchable: true }
        ]
    });

    // Filtr dat utworzenia
    $.fn.dataTable.ext.search.push(
        function(settings, data, dataIndex) {
            const min = $('#uploadedFrom').val();
            const max = $('#uploadedTo').val();
            const dateStr = data[6]; // kolumna "Dodano"
            if (!dateStr) return true;

            const docDate = new Date(dateStr);
            if (min && docDate < new Date(min)) return false;
            if (max && docDate > new Date(max)) return false;
            return true;
        }
    );

    $('#uploadedFrom, #uploadedTo').on('change', function() {
        table.draw();
    });

    // Sekcja -> Podsekcja -> Artykuł
    $('#sectionFilter').on('change', function () {
        const sectionId = $(this).val();
        const subs = $('#dataStore').find('[data-section-id="' + sectionId + '"]');
        const $subSelect = $('#subsectionFilter');
        const $artSelect = $('#articleFilter');

        $subSelect.empty();
        $artSelect.empty().append('<option value="">Wybierz podsekcję najpierw</option>').prop('disabled', true);

        if (!sectionId) {
            $subSelect.append('<option value="">Wybierz sekcję najpierw</option>').prop('disabled', true);
            table.column(7).search('').draw();
            table.column(8).search('').draw();
            table.column(9).search('').draw();
            return;
        }

        $subSelect.append('<option value="">Wszystkie</option>');
        subs.each(function () {
            const sid = $(this).attr('data-sub-id');
            const sname = $(this).attr('data-sub-name');
            const dart = $(this).attr('data-articles') || '';
            $subSelect.append($('<option>').val(sid).text(sname).attr('data-articles', dart));
        });
        $subSelect.prop('disabled', false);

        table.column(7).search('^' + sectionId + '$', true, false).draw();
        table.column(8).search('').draw();
        table.column(9).search('').draw();
    });

    $('#subsectionFilter').on('change', function () {
        const subId = $(this).val();
        const selectedOpt = $(this).find('option:selected');
        const articlesData = selectedOpt.attr('data-articles') || '';
        const $artSelect = $('#articleFilter');
        $artSelect.empty();

        if (!subId) {
            $artSelect.append('<option value="">Wybierz podsekcję najpierw</option>').prop('disabled', true);
            table.column(8).search('').draw();
            table.column(9).search('').draw();
            return;
        }

        $artSelect.append('<option value="">Wszystkie</option>');
        if (articlesData) {
            const articlesArr = articlesData.split(',');
            articlesArr.forEach(function (entry) {
                const parts = entry.split('|');
                const aid = parts[0];
                const atitle = parts[1] || aid;
                $artSelect.append($('<option>').val(aid).text(atitle));
            });
        }
        $artSelect.prop('disabled', false);
        table.column(8).search('^' + subId + '$', true, false).draw();
        table.column(9).search('').draw();
    });

    $('#articleFilter').on('change', function () {
        const artId = $(this).val();
        table.column(9).search(artId ? '^' + artId + '$' : '', true, false).draw();
    });

    $('#fileTypeFilter').on('change', function () {
        const val = $(this).val();
        if (!val) table.column(10).search('').draw();
        else if (val === 'inne') table.column(10).search('^(?!pdf$|docx$|xlsx$|jpg$|png$|txt$).*', true, false).draw();
        else table.column(10).search('^' + val + '$', true, false).draw();
    });

});