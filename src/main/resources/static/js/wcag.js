// 🔧 WCAG + DataTables: Kontrast, czcionka, filtrowanie i renderowanie kart
document.addEventListener("DOMContentLoaded", function () {

    // ===============================
    // 🟡 WCAG: Kontrast i rozmiar czcionki
    // ===============================
    const body = document.body;
    const contrastBtn = document.getElementById("contrastToggle");
    const incBtn = document.getElementById("fontIncrease");
    const decBtn = document.getElementById("fontDecrease");
    const resetBtn = document.getElementById("fontReset");

    // Przywrócenie ustawień z localStorage
    if (localStorage.getItem("highContrast") === "true") {
        body.classList.add("high-contrast");
    }
    if (localStorage.getItem("fontSize")) {
        body.style.fontSize = localStorage.getItem("fontSize");
    }

    // Kontrast
    if (contrastBtn) {
        contrastBtn.addEventListener("click", () => {
            body.classList.toggle("high-contrast");
            localStorage.setItem("highContrast", body.classList.contains("high-contrast"));
        });
    }

    // Zmiana rozmiaru czcionki
    const changeFontSize = (delta) => {
        let current = parseFloat(window.getComputedStyle(body).fontSize);
        let newSize = current + delta;
        if (newSize < 12) newSize = 12;
        if (newSize > 24) newSize = 24;
        body.style.fontSize = newSize + "px";
        localStorage.setItem("fontSize", newSize + "px");
    };

    if (incBtn) incBtn.addEventListener("click", () => changeFontSize(1));
    if (decBtn) decBtn.addEventListener("click", () => changeFontSize(-1));
    if (resetBtn) {
        resetBtn.addEventListener("click", () => {
            body.style.fontSize = "";
            localStorage.removeItem("fontSize");
        });
    }

    // ===============================
    // 🟢 DataTables + filtrowanie i dynamiczne renderowanie kart
    // ===============================
    if (typeof $ !== "undefined" && $("#hiddenTable").length > 0) {

        var articlesData = [];
        $("#articlesData > div").each(function() {
            articlesData.push({
                id: $(this).data("id"),
                title: $(this).data("title"),
                publishedAt: $(this).data("published"),
                publishedRaw: $(this).data("publishedraw"),
                updatedAt: $(this).data("updated") || "Brak modyfikacji",
                updatedRaw: $(this).data("updatedraw") || null,
                url: $(this).data("url")
            });
        });

        var table = $('#hiddenTable').DataTable({
            data: articlesData,
            columns: [
                { data: "title" },
                { data: "publishedRaw" },
                { data: "updatedRaw" }
            ],
            order: [[1, 'desc']],
            paging: true,
            searching: true,
            info: true,
            dom: 'lrtip',
            language: {
                "search": "Szukaj:",
                "lengthMenu": "Pokaż _MENU_ wpisów",
                "info": "Wyświetlono _START_–_END_ z _TOTAL_",
                "paginate": {
                    "previous": "Poprzednia",
                    "next": "Następna"
                },
                "emptyTable": "Brak danych do wyświetlenia"
            },
            drawCallback: function() {
                var api = this.api();
                var container = $("#articlesList");
                container.empty();

                api.rows({page:'current'}).every(function() {
                    var d = this.data();
                    var card = $(`
                        <div class="col-12">
                            <div class="card mb-3 h-100 card-hover cursor-pointer"
                                 tabindex="0" role="link"
                                 aria-label="Otwórz artykuł: ${d.title}">
                                <div class="card-body">
                                    <h5 class="card-title">${d.title}</h5>
                                    <p class="card-text mb-1"><strong>Opublikowano:</strong> ${d.publishedAt}</p>
                                    <p class="card-text"><strong>Modyfikacja:</strong> ${d.updatedAt}</p>
                                </div>
                            </div>
                        </div>
                    `);

                    card.find(".card").on("click keydown", function(e) {
                        if (e.type === "click" || e.key === "Enter" || e.key === " ") {
                            e.preventDefault();
                            window.location.href = d.url;
                        }
                    });

                    container.append(card);
                });
            }
        });

        // Przenoszenie elementów sterujących DataTables
        table.on('init', function() {
            $('#hiddenTable_filter').appendTo('#articlesSearch');
            $('#hiddenTable_length').appendTo('#articlesLength');
            $('#hiddenTable_info').appendTo('#articlesInfo');
            $('#hiddenTable_paginate').appendTo('#articlesPagination');
        });

        // Filtrowanie po dacie publikacji i aktualizacji
        $.fn.dataTable.ext.search.push(
            function(settings, data, dataIndex) {
                var pubFrom = $('#publishedFrom').val();
                var pubTo = $('#publishedTo').val();
                var updFrom = $('#updatedFrom').val();
                var updTo = $('#updatedTo').val();

                var pubDate = articlesData[dataIndex].publishedRaw ? new Date(articlesData[dataIndex].publishedRaw) : null;
                var updDate = articlesData[dataIndex].updatedRaw ? new Date(articlesData[dataIndex].updatedRaw) : null;

                if(pubFrom && (!pubDate || pubDate < new Date(pubFrom))) return false;
                if(pubTo && (!pubDate || pubDate > new Date(pubTo + 'T23:59:59'))) return false;
                if(updFrom && (!updDate || updDate < new Date(updFrom))) return false;
                if(updTo && (!updDate || updDate > new Date(updTo + 'T23:59:59'))) return false;

                return true;
            }
        );

        $('#publishedFrom, #publishedTo, #updatedFrom, #updatedTo').change(function() {
            table.draw();
        });
    }
});
