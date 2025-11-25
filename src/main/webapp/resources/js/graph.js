"use strict";

let currentR = parseFloat(document.getElementById('pointForm:r')?.value || "1.0");

function drawPoint(x, y, r, result, isR) {
    const pointsContainer = document.getElementById("pointsContainer");
    if (!pointsContainer) {
        console.error("pointsContainer not found");
        return;
    }

    const circle = document.createElementNS("http://www.w3.org/2000/svg", "circle");

    const scale = 100 / currentR;
    const scaledX = x * scale + 150;
    const scaledY = -y * scale + 150;

    circle.setAttribute("cx", scaledX);
    circle.setAttribute("cy", scaledY);
    circle.setAttribute("r", "3");

    if (result && isR) {
        circle.setAttribute("fill", "#09a53d");
        circle.setAttribute("class", "point-hit");
    } else if (!result && isR) {
        circle.setAttribute("fill", "#a50909");
        circle.setAttribute("class", "point-miss");
    } else {
        circle.setAttribute("fill", "#ffcf40");
        circle.setAttribute("class", "point-notR");
    }

    circle.style.transition = "none";
    circle.style.animation = "none";

    pointsContainer.appendChild(circle);
}

function redrawAllPoints() {
    if (1 > currentR && currentR > 4) {
        return;
    }
    const pointsContainer = document.getElementById("pointsContainer");
    if (!pointsContainer) {
        console.error("pointsContainer not found");
        return;
    }

    const points = pointsContainer.querySelectorAll('circle');
    points.forEach(point => point.remove());

    const table = document.querySelector('.results-table tbody');
    if (!table) {
        console.log("Table not found or empty");
        return;
    }

    const rows = table.rows;
    console.log(`Found ${rows.length} rows in table`);

    for (let i = 0; i < rows.length; i++) {
        const cells = rows[i].cells;

        if (cells.length < 4) continue;

        const xText = cells[0].querySelector('.result-x')?.textContent || cells[0].textContent;
        const yText = cells[1].querySelector('.result-y')?.textContent || cells[1].textContent;
        const rText = cells[2].querySelector('.result-r')?.textContent || cells[2].textContent;
        const resultText = cells[3].querySelector('.result-hit')?.textContent || cells[3].textContent;

        const x = parseFloat(xText.trim());
        const y = parseFloat(yText.trim());
        const r = parseFloat(rText.trim());
        const result = resultText.trim() === 'Попадает';
        const isR = r === currentR;

        console.log(`Point ${i}: x=${x}, y=${y}, r=${r}, result=${result}`);

        if (!isNaN(x) && !isNaN(y) && !isNaN(r) && 1 <= currentR && currentR <= 4) {
            drawPoint(x, y, r, result, isR);
        }
    }
}

function transformSvgToPlane(svgX, svgY) {
    const scale = 100 / currentR;
    const planeX = (svgX - 150) / scale;
    const planeY = (150 - svgY) / scale;
    return { x: planeX, y: planeY };
}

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

        const planeCoords = transformSvgToPlane(x, y);

        console.log('Клик на графике:', {
            svgX: x,
            svgY: y,
            planeX: planeCoords.x,
            planeY: planeCoords.y,
            currentR: currentR
        });

        const clickXInput = document.getElementById('graphForm:clickX');
        const clickYInput = document.getElementById('graphForm:clickY');
        const clickRInput = document.getElementById('graphForm:clickR');

        if (clickXInput && clickYInput && clickRInput) {
            clickXInput.value = x;
            clickYInput.value = y;
            clickRInput.value = currentR;

            const clickBtn = document.getElementById('graphForm:graphClickBtn');
            if (clickBtn) {
                clickBtn.click();
                setTimeout(redrawAllPoints, 200);
            } else {
                console.error("graphClickBtn not found");
            }
        } else {
            console.error("Click inputs not found");
        }
    });
}

function setupRadiusChangeHandler() {
    const rInput = document.getElementById('pointForm:r');
    if (!rInput) {
        console.error("R input not found");
        return;
    }

    rInput.addEventListener('change', function() {
    currentR = parseFloat(this.value);
        if (1 <= parseFloat(this.value) && parseFloat(this.value) <= 4) {
            redrawAllPoints();
        } else {

        }
    });
}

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

function setupAjaxHandler() {
    if (typeof jsf !== 'undefined' && jsf.ajax) {
        jsf.ajax.addOnEvent(function(data) {
            if (data.status === 'success') {
                console.log("AJAX success, redrawing points");
                setTimeout(redrawAllPoints, 100);
            }
        });
    }
}

function addPreventionStyles() {
    const style = document.createElement('style');
    style.textContent = `
        .point-hit, .point-miss, .point-notR {
            transition: none;
            animation: none;
        }
        #pointsContainer circle {
            transition: none;
            animation: none;
        }
    `;
    document.head.appendChild(style);
}

function initGraph() {
    console.log("Initializing graph...");

    addPreventionStyles();

    setTimeout(function() {
        setupGraphClickHandler();
        setupRadiusChangeHandler();
        observeTableChanges();
        setupAjaxHandler();
        redrawAllPoints();

        console.log("Graph initialization complete");
    }, 100);
}

if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initGraph);
} else {
    initGraph();
}