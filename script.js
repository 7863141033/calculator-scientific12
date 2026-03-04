let currentInput = "0";
let lastResult = 0;
let lastOperator = "";
let newNumber = true;
let history = [];

const display = document.getElementById("display");
const historyDisplay = document.getElementById("historyDisplay");
const historyList = document.getElementById("historyList");

function updateDisplay() {
    display.value = currentInput;
}

function appendNumber(num) {
    if (newNumber && num !== ".") {
        currentInput = num;
        newNumber = false;
    } else if (num === "." && currentInput.includes(".")) {
        return;
    } else {
        currentInput += num;
    }
    historyDisplay.textContent = currentInput;
    updateDisplay();
}

function appendOperator(op) {
    if (currentInput !== "") {
        if (lastOperator !== "") {
            calculate();
        } else {
            lastResult = evaluateExpression(currentInput);
        }
        lastOperator = op;
        newNumber = true;
    }
}

function appendFunction(func) {
    if (newNumber) {
        currentInput = func;
        newNumber = false;
    } else {
        currentInput += func;
    }
    updateDisplay();
}

function appendPower() {
    if (currentInput !== "") {
        const result = evaluateExpression(currentInput) ** 2;
        currentInput = result.toString();
        newNumber = true;
        updateDisplay();
    }
}

function appendPower2() {
    appendOperator("^");
}

function usePi() {
    currentInput = Math.PI.toString();
    newNumber = true;
    updateDisplay();
}

function useE() {
    currentInput = Math.E.toString();
    newNumber = true;
    updateDisplay();
}

function toggleSign() {
    if (currentInput !== "") {
        const num = evaluateExpression(currentInput);
        currentInput = (-num).toString();
        updateDisplay();
    }
}

function deleteLast() {
    if (currentInput.length > 1) {
        currentInput = currentInput.slice(0, -1);
    } else {
        currentInput = "0";
        newNumber = true;
    }
    updateDisplay();
}

function clearDisplay() {
    currentInput = "0";
    lastOperator = "";
    lastResult = 0;
    newNumber = true;
    historyDisplay.textContent = "0";
    updateDisplay();
}

function calculate() {
    if (currentInput !== "" && lastOperator !== "") {
        const secondOperand = evaluateExpression(currentInput);
        let result = 0;

        switch (lastOperator) {
            case "+":
                result = lastResult + secondOperand;
                break;
            case "-":
                result = lastResult - secondOperand;
                break;
            case "*":
                result = lastResult * secondOperand;
                break;
            case "/":
                result = secondOperand !== 0 ? lastResult / secondOperand : 0;
                break;
            case "^":
                result = Math.pow(lastResult, secondOperand);
                break;
        }

        const calculation = `${lastResult} ${lastOperator} ${secondOperand} = ${result}`;
        history.push(calculation);
        updateHistoryList();

        currentInput = result.toString();
        historyDisplay.textContent = currentInput;
        updateDisplay();
        lastOperator = "";
        newNumber = true;
    }
}

function evaluateExpression(expr) {
    try {
        expr = expr.toString();

        // Trigonometric functions (in degrees)
        if (expr.includes("sin(")) {
            const match = expr.match(/sin\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.sin((value * Math.PI) / 180);
            }
        }
        if (expr.includes("cos(")) {
            const match = expr.match(/cos\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.cos((value * Math.PI) / 180);
            }
        }
        if (expr.includes("tan(")) {
            const match = expr.match(/tan\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.tan((value * Math.PI) / 180);
            }
        }
        if (expr.includes("log(")) {
            const match = expr.match(/log\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.log10(value);
            }
        }
        if (expr.includes("ln(")) {
            const match = expr.match(/ln\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.log(value);
            }
        }
        if (expr.includes("sqrt(")) {
            const match = expr.match(/sqrt\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.sqrt(value);
            }
        }
        if (expr.includes("abs(")) {
            const match = expr.match(/abs\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return Math.abs(value);
            }
        }
        if (expr.includes("1/(")) {
            const match = expr.match(/1\/\(([^)]+)\)/);
            if (match) {
                const value = evaluateExpression(match[1]);
                return 1 / value;
            }
        }

        // Evaluate mathematical expression
        // eslint-disable-next-line no-eval
        const result = Function('"use strict"; return (' + expr + ')')();
        return result;
    } catch (error) {
        return 0;
    }
}

function updateHistoryList() {
    historyList.innerHTML = "";
    for (let i = history.length - 1; i >= 0; i--) {
        const item = document.createElement("div");
        item.className = "history-item";
        item.textContent = history[i];
        item.onclick = () => {
            const result = history[i].split(" = ").pop();
            currentInput = result;
            newNumber = true;
            updateDisplay();
        };
        historyList.appendChild(item);
    }
}

function clearHistory() {
    history = [];
    historyList.innerHTML = "";
}

// Initialize display
updateDisplay();
