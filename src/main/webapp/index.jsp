<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calculator</title>
    <style>
        @import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;500;600;700&display=swap');

        * { margin: 0; padding: 0; box-sizing: border-box; }

        body {
            font-family: 'Orbitron', monospace;
            background: #000000;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            gap: 0;
        }

        /* ===== IMPORT BAR (above calculator) ===== */
        .import-bar {
            width: 380px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 0 4px 14px 4px;
        }

        .import-label {
            font-size: 9px;
            letter-spacing: 3px;
            color: rgba(255, 149, 0, 0.35);
            font-weight: 500;
            text-transform: uppercase;
        }

        .btn-import {
            display: flex;
            align-items: center;
            gap: 8px;
            padding: 9px 18px;
            background: transparent;
            border: 1px solid rgba(255, 149, 0, 0.5);
            border-radius: 8px;
            color: #ff9500;
            font-family: 'Orbitron', monospace;
            font-size: 9px;
            font-weight: 700;
            letter-spacing: 2.5px;
            cursor: pointer;
            transition: all 0.2s;
        }

        .btn-import:hover {
            background: rgba(255, 149, 0, 0.08);
            border-color: #ff9500;
            box-shadow: 0 0 16px rgba(255, 149, 0, 0.2);
        }

        .btn-import:active { transform: scale(0.94); }

        .btn-import svg {
            width: 12px;
            height: 12px;
            fill: #ff9500;
        }

        /* ===== CALCULATOR BODY ===== */
        .calculator {
            width: 380px;
            background: #1e1e20;
            border-radius: 24px;
            padding: 18px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.8);
        }

        /* ===== DISPLAY ===== */
        .display {
            background: #111113;
            border-radius: 14px;
            padding: 18px 20px;
            margin-bottom: 16px;
            min-height: 90px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            gap: 4px;
        }

        .display .expression {
            font-size: 13px;
            color: rgba(255, 149, 0, 0.45);
            letter-spacing: 1px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            text-align: right;
        }

        .display .result {
            font-size: 38px;
            font-weight: 700;
            color: #ff9500;
            text-shadow: 0 0 18px rgba(255, 149, 0, 0.5);
            letter-spacing: 2px;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            text-align: right;
        }

        /* ===== MAIN BUTTON GRID ===== */
        .btn-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 10px;
        }

        .btn {
            height: 68px;
            border: none;
            border-radius: 16px;
            font-family: 'Orbitron', monospace;
            font-size: 24px;
            font-weight: 500;
            cursor: pointer;
            color: #ff9500;
            background: #2c2c2e;
            box-shadow: 0 4px 10px rgba(0,0,0,0.5);
            transition: background 0.1s, transform 0.1s;
            line-height: 1;
        }

        .btn:hover  { background: #3a3a3c; }
        .btn:active { transform: scale(0.91); background: #222224; }

        /* ===== PLUGIN BUTTONS ROW ===== */
        .plugin-row {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 10px;
            margin-top: 10px;
        }

        .plugin-row:empty { display: none; }

        .btn-plugin {
            height: 54px;
            border: none;
            border-radius: 14px;
            font-family: 'Orbitron', monospace;
            font-size: 15px;
            font-weight: 500;
            cursor: pointer;
            color: #30d158;
            background: #2c2c2e;
            box-shadow: 0 4px 10px rgba(0,0,0,0.5);
            transition: background 0.1s, transform 0.1s;
        }

        .btn-plugin:hover  { background: #3a3a3c; }
        .btn-plugin:active { transform: scale(0.91); }

        /* ===== Hidden file input ===== */
        #fileInput { display: none; }
    </style>
</head>
<body>

<!-- IMPORT bar above the calculator -->
<div class="import-bar">
    <span class="import-label">Plugin Calculator</span>
    <button class="btn-import" onclick="document.getElementById('fileInput').click()">
        <svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
            <path d="M12 16l-6-6h4V4h4v6h4l-6 6zm-7 2h14v2H5v-2z"/>
        </svg>
        IMPORT
    </button>
</div>

<div class="calculator">

    <!-- Display -->
    <div class="display">
        <div class="expression" id="expression"></div>
        <div class="result" id="result">0</div>
    </div>

    <!-- Hidden file input -->
    <input type="file" id="fileInput" accept=".jar" onchange="uploadPlugin(this)">

    <!-- Button grid: 9 8 7 / | 6 5 4 × | 3 2 1 − | C 0 = + -->
    <div class="btn-grid">
        <button class="btn" onclick="appendNum('9')">9</button>
        <button class="btn" onclick="appendNum('8')">8</button>
        <button class="btn" onclick="appendNum('7')">7</button>
        <button class="btn" onclick="setOperator('/')">/</button>

        <button class="btn" onclick="appendNum('6')">6</button>
        <button class="btn" onclick="appendNum('5')">5</button>
        <button class="btn" onclick="appendNum('4')">4</button>
        <button class="btn" onclick="setOperator('*')">x</button>

        <button class="btn" onclick="appendNum('3')">3</button>
        <button class="btn" onclick="appendNum('2')">2</button>
        <button class="btn" onclick="appendNum('1')">1</button>
        <button class="btn" onclick="setOperator('-')">-</button>

        <button class="btn" onclick="clearAll()">C</button>
        <button class="btn" onclick="appendNum('0')">0</button>
        <button class="btn" onclick="calculate()">=</button>
        <button class="btn" onclick="setOperator('+')">+</button>
    </div>

    <!-- Plugin buttons appear here after import (green, below main grid) -->
    <div class="plugin-row" id="pluginRow"></div>
</div>

<script>
    var currentValue  = '0';
    var previousValue = '';
    var currentOp     = null;
    var shouldReset   = false;

    var exprEl  = document.getElementById('expression');
    var resEl   = document.getElementById('result');
    var plugRow = document.getElementById('pluginRow');

    function appendNum(n) {
        if (shouldReset) { currentValue = ''; shouldReset = false; }
        currentValue = (currentValue === '0') ? n : currentValue + n;
        resEl.textContent = currentValue;
    }

    function setOperator(op) {
        if (currentOp && !shouldReset) calculate();
        previousValue = currentValue;
        currentOp = op;
        shouldReset = true;
        var sym = {'+':'+', '-':'-', '*':'x', '/':'/'}[op] || op;
        exprEl.textContent = previousValue + ' ' + sym;
    }

    function calculate() {
        if (!currentOp || shouldReset) return;
        var sym = {'+':'+', '-':'-', '*':'x', '/':'/'}[currentOp] || currentOp;
        exprEl.textContent = previousValue + ' ' + sym + ' ' + currentValue + ' =';

        var data = new URLSearchParams();
        data.append('operand1', previousValue);
        data.append('operand2', currentValue);
        data.append('operation', currentOp);

        fetch('api/calculate', { method: 'POST', body: data })
            .then(function(r) { return r.json(); })
            .then(function(j) {
                resEl.textContent = j.error ? 'Err' : j.result;
                if (!j.error) currentValue = j.result;
                currentOp = null;
                shouldReset = true;
            })
            .catch(function() { resEl.textContent = 'Err'; });
    }

    function clearAll() {
        currentValue = '0'; previousValue = '';
        currentOp = null; shouldReset = false;
        exprEl.textContent = ''; resEl.textContent = '0';
    }

    function usePlugin(name, symbol) {
        exprEl.textContent = symbol + '(' + currentValue + ')';
        var data = new URLSearchParams();
        data.append('operand1', currentValue);
        data.append('operation', name);

        fetch('api/calculate', { method: 'POST', body: data })
            .then(function(r) { return r.json(); })
            .then(function(j) {
                resEl.textContent = j.error ? 'Err' : j.result;
                if (!j.error) currentValue = j.result;
                shouldReset = true;
            })
            .catch(function() { resEl.textContent = 'Err'; });
    }

    function addPluginButton(name, symbol, displayName) {
        if (document.getElementById('plugin-' + name)) return;
        var btn = document.createElement('button');
        btn.className   = 'btn-plugin';
        btn.id          = 'plugin-' + name;
        btn.textContent = symbol;
        btn.title       = displayName;
        btn.onclick     = function() { usePlugin(name, symbol); };
        plugRow.appendChild(btn);
    }

    // Upload JAR — no popup
    function uploadPlugin(input) {
        if (!input.files || !input.files[0]) return;
        var file = input.files[0];
        if (!file.name.endsWith('.jar')) { input.value = ''; return; }

        var formData = new FormData();
        formData.append('pluginFile', file);

        fetch('api/plugins', { method: 'POST', body: formData })
            .then(function(r) { return r.json(); })
            .then(function(j) {
                if (j.success) addPluginButton(j.name, j.symbol, j.displayName);
            });

        input.value = '';
    }

    // Load already-imported plugins on page load
    fetch('api/plugins')
        .then(function(r) { return r.json(); })
        .then(function(j) {
            if (j.imported) {
                j.imported.forEach(function(p) {
                    addPluginButton(p.name, p.symbol, p.displayName);
                });
            }
        });
</script>
</body>
</html>
