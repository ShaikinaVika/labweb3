"use strict";

// Глобальные переменные
let currentR = parseFloat(document.getElementById('pointForm:r')?.value || "1.0");

// Функция для отрисовки точки
function drawPoint(x, y, r, result) {
    const pointsContainer = document.getElementById("pointsContainer");
    if (!pointsContainer) {
        console.error("pointsContainer not found");
        return;
    }

    const circle = document.createElementNS("http://www.w3.org/2000/svg", "circle");

    // Правильное масштабирование координат и размера
    const scale = 100 / currentR;
    const scaledX = x * scale + 150;
    const scaledY = -y * scale + 150;

    // Масштабируем размер точки в зависимости от R
    const pointSize = Math.max(2, 3 * (currentR / 3)); // Минимальный размер 2, масштабируем от R=3

    circle.setAttribute("cx", scaledX);
    circle.setAttribute("cy", scaledY);
    circle.setAttribute("r", pointSize.toString());

    // Устанавливаем все атрибуты сразу
    if (result) {
        circle.setAttribute("fill", "#09a53d");
        circle.setAttribute("class", "point-hit");
    } else {
        circle.setAttribute("fill", "#a50909");
        circle.setAttribute("class", "point-miss");
    }

    // Добавляем стиль для предотвращения анимации
    circle.style.transition = "none";
    circle.style.animation = "none";

    pointsContainer.appendChild(circle);
}

// Функция для перерисовки всех точек
function redrawAllPoints() {
    // Очищаем существующие точки
    const pointsContainer = document.getElementById("pointsContainer");
    if (!pointsContainer) {
        console.error("pointsContainer not found");
        return;
    }

    // Используем временный контейнер для предотвращения мигания
    const tempContainer = document.createElementNS("http://www.w3.org/2000/svg", "g");
    tempContainer.id = "tempPointsContainer";

    // Получаем все строки таблицы
    const table = document.querySelector('.results-table tbody');
    if (!table) {
        console.log("Table not found or empty");
        return;
    }

    const rows = table.rows;
    console.log(`Found ${rows.length} rows in table`);

    // Сначала создаем все точки во временном контейнере
    for (let i = 0; i < rows.length; i++) {
        const cells = rows[i].cells;

        if (cells.length < 4) continue;

        // Получаем данные из ячеек
        const xText = cells[0].querySelector('.result-x')?.textContent || cells[0].textContent;
        const yText = cells[1].querySelector('.result-y')?.textContent || cells[1].textContent;
        const rText = cells[2].querySelector('.result-r')?.textContent || cells[2].textContent;
        const resultText = cells[3].querySelector('.result-hit')?.textContent || cells[3].textContent;

        const x = parseFloat(xText.trim());
        const y = parseFloat(yText.trim());
        const r = parseFloat(rText.trim());
        const result = resultText.trim() === 'Попадает';

        console.log(`Point ${i}: x=${x}, y=${y}, r=${r}, result=${result}`);

        // Рисуем точку, если данные валидны
        if (!isNaN(x) && !isNaN(y) && !isNaN(r)) {
            // Создаем точку напрямую в основном контейнере
            const circle = document.createElementNS("http://www.w3.org/2000/svg", "circle");

            const scale = 100 / currentR;
            const scaledX = x * scale + 150;
            const scaledY = -y * scale + 150;
            const pointSize = Math.max(2, 3 * (currentR / 3));

            circle.setAttribute("cx", scaledX.toString());
            circle.setAttribute("cy", scaledY.toString());
            circle.setAttribute("r", pointSize.toString());

            if (result) {
                circle.setAttribute("fill", "#09a53d");
                circle.setAttribute("class", "point-hit");
            } else {
                circle.setAttribute("fill", "#a50909");
                circle.setAttribute("class", "point-miss");
            }

            // Отключаем любые переходы и анимации
            circle.style.transition = "none";
            circle.style.animation = "none";

            pointsContainer.appendChild(circle);
        }
    }
}

// Функция для преобразования координат SVG в системные координаты
function transformSvgToPlane(svgX, svgY) {
    const scale = 100 / currentR;
    const planeX = (svgX - 150) / scale;
    const planeY = (150 - svgY) / scale;
    return { x: planeX, y: planeY };
}

// Обработчик клика по графику
function setupGraphClickHandler() {
    const graph = document.getElementById('areaGraph');
    if (!graph) {
        console.error("areaGraph not found");
        return;
    }

    graph.addEventListener('click', function(event) {
        const rect = this.getBoundingClientRect();
        const x = event.clientX - rect.left;
        const y = event.clientY - rect.top;

        // Обновляем текущий R
        const rInput = document.getElementById('pointForm:r');
        if (rInput) {
            currentR = parseFloat(rInput.value);
        }

        const planeCoords = transformSvgToPlane(x, y);

        console.log('Клик на графике:', {
            svgX: x,
            svgY: y,
            planeX: planeCoords.x,
            planeY: planeCoords.y,
            currentR: currentR
        });

        // Заполняем скрытые поля
        const clickXInput = document.getElementById('graphForm:clickX');
        const clickYInput = document.getElementById('graphForm:clickY');

        if (clickXInput && clickYInput) {
            clickXInput.value = x;
            clickYInput.value = y;

            // Нажимаем скрытую кнопку
            const clickBtn = document.getElementById('graphForm:graphClickBtn');
            if (clickBtn) {
                clickBtn.click();
            } else {
                console.error("graphClickBtn not found");
            }
        } else {
            console.error("Click inputs not found");
        }
    });
}

// Обработчик изменения радиуса
function setupRadiusChangeHandler() {
    const rInput = document.getElementById('pointForm:r');
    if (!rInput) {
        console.error("R input not found");
        return;
    }

    rInput.addEventListener('change', function() {
        currentR = parseFloat(this.value);
        console.log("R changed to:", currentR);
        redrawAllPoints();
    });
}

// Функция для наблюдения за изменениями в таблице
function observeTableChanges() {
    const table = document.getElementById('resultsForm:resultsTable');
    if (table) {
        const observer = new MutationObserver(function(mutations) {
            let shouldRedraw = false;
            mutations.forEach(function(mutation) {
                if (mutation.type === 'childList' || mutation.type === 'subtree') {
                    shouldRedraw = true;
                }
            });
            if (shouldRedraw) {
                console.log("Table changed, redrawing points");
                setTimeout(redrawAllPoints, 50);
            }
        });

        observer.observe(table, {
            childList: true,
            subtree: true,
            characterData: true
        });

        console.log("Table observer started");
    } else {
        console.error("Results table not found for observation");
    }
}

// Обработчик для AJAX событий
function setupAjaxHandler() {
    if (typeof jsf !== 'undefined' && jsf.ajax) {
        jsf.ajax.addOnEvent(function(data) {
            if (data.status === 'success') {
                console.log("AJAX success, redrawing points");
                setTimeout(redrawAllPoints, 100);
            }
        });
    } else {
        console.log("JSF AJAX not available, using fallback");
        // Альтернативный способ: перерисовываем точки каждые 500мс
        setInterval(redrawAllPoints, 500);
    }
}

// Добавляем CSS для предотвращения анимаций
function addPreventionStyles() {
    const style = document.createElement('style');
    style.textContent = `
        .point-hit, .point-miss {
            transition: none !important;
            animation: none !important;
        }
        #pointsContainer circle {
            transition: none !important;
            animation: none !important;
        }
    `;
    document.head.appendChild(style);
}

// Инициализация при загрузке страницы
function initGraph() {
    console.log("Initializing graph...");

    // Добавляем стили для предотвращения анимаций
    addPreventionStyles();

    // Даем время для полной загрузки DOM
    setTimeout(function() {
        setupGraphClickHandler();
        setupRadiusChangeHandler();
        observeTableChanges();
        setupAjaxHandler();
        redrawAllPoints();

        console.log("Graph initialization complete");
    }, 100);
}

// Запуск инициализации когда DOM готов
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initGraph);
} else {
    initGraph();
}