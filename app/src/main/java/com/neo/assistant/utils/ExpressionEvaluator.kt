package com.neo.assistant.utils

import java.util.Stack
import kotlin.math.sqrt
import kotlin.math.pow

/**
 * Expression evaluator for calculator functionality.
 * Supports: +, -, *, /, %, sqrt, power
 * Handles Hindi math words: jama(+), ghata(-), guna(*), bhag(/), ka percent(%)
 */
object ExpressionEvaluator {

    /**
     * Pre-processes Hindi math words into standard operators.
     */
    fun preprocessHindiMath(input: String): String {
        var expr = input.lowercase()
            .replace("jama", "+").replace("jod", "+").replace("plus", "+")
            .replace("ghata", "-").replace("minus", "-").replace("kam", "-")
            .replace("guna", "*").replace("into", "*").replace("times", "*")
            .replace("bhag", "/").replace("divided by", "/").replace("upon", "/")
            .replace("ka percent", "%").replace("percent", "%").replace("percentage", "%")
            .replace("ka square root", " sqrt ").replace("square root", " sqrt ")
            .replace("ka power", " ^ ").replace("power", " ^ ")
            .replace("x", "*").replace("×", "*").replace("÷", "/")
            .replace(",", "")
            .trim()

        // Convert Hindi number words in the expression
        for ((word, number) in Constants.HINDI_NUMBER_MAP) {
            expr = expr.replace("\\b$word\\b".toRegex(), number)
        }

        return expr
    }

    /**
     * Evaluates a mathematical expression string and returns the result.
     * Returns null if the expression is invalid.
     */
    fun evaluate(expression: String): Double? {
        return try {
            val preprocessed = preprocessHindiMath(expression)
            val tokens = tokenize(preprocessed)
            val postfix = infixToPostfix(tokens)
            evaluatePostfix(postfix)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Evaluates and returns a formatted result string.
     */
    fun evaluateFormatted(expression: String): String {
        val result = evaluate(expression) ?: return "Calculation mein error hai"

        // Format: remove trailing .0 for whole numbers
        return if (result == result.toLong().toDouble()) {
            result.toLong().toString()
        } else {
            String.format("%.2f", result)
        }
    }

    private fun tokenize(expression: String): List<String> {
        val tokens = mutableListOf<String>()
        var current = StringBuilder()

        for (char in expression) {
            when {
                char.isDigit() || char == '.' -> current.append(char)
                char in "+-*/%^" -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current = StringBuilder()
                    }
                    tokens.add(char.toString())
                }
                char == '(' || char == ')' -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current = StringBuilder()
                    }
                    tokens.add(char.toString())
                }
                char == ' ' -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current = StringBuilder()
                    }
                }
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())

        return tokens
    }

    private fun precedence(op: String): Int = when (op) {
        "+", "-" -> 1
        "*", "/", "%" -> 2
        "^" -> 3
        else -> 0
    }

    private fun infixToPostfix(tokens: List<String>): List<String> {
        val output = mutableListOf<String>()
        val stack = Stack<String>()

        for (token in tokens) {
            when {
                token.toDoubleOrNull() != null -> output.add(token)
                token == "sqrt" -> stack.push(token)
                token == "(" -> stack.push(token)
                token == ")" -> {
                    while (stack.isNotEmpty() && stack.peek() != "(") {
                        output.add(stack.pop())
                    }
                    if (stack.isNotEmpty()) stack.pop() // remove "("
                    if (stack.isNotEmpty() && stack.peek() == "sqrt") {
                        output.add(stack.pop())
                    }
                }
                token in "+-*/%^" -> {
                    while (stack.isNotEmpty() && stack.peek() != "(" &&
                        precedence(stack.peek()) >= precedence(token)) {
                        output.add(stack.pop())
                    }
                    stack.push(token)
                }
            }
        }

        while (stack.isNotEmpty()) output.add(stack.pop())
        return output
    }

    private fun evaluatePostfix(postfix: List<String>): Double {
        val stack = Stack<Double>()

        for (token in postfix) {
            when {
                token.toDoubleOrNull() != null -> stack.push(token.toDouble())
                token == "sqrt" -> {
                    val a = stack.pop()
                    stack.push(sqrt(a))
                }
                token == "+" -> {
                    val b = stack.pop(); val a = stack.pop()
                    stack.push(a + b)
                }
                token == "-" -> {
                    val b = stack.pop(); val a = stack.pop()
                    stack.push(a - b)
                }
                token == "*" -> {
                    val b = stack.pop(); val a = stack.pop()
                    stack.push(a * b)
                }
                token == "/" -> {
                    val b = stack.pop(); val a = stack.pop()
                    if (b == 0.0) throw ArithmeticException("Division by zero")
                    stack.push(a / b)
                }
                token == "%" -> {
                    val b = stack.pop(); val a = stack.pop()
                    stack.push(a * b / 100.0)
                }
                token == "^" -> {
                    val b = stack.pop(); val a = stack.pop()
                    stack.push(a.pow(b))
                }
            }
        }
        return stack.pop()
    }
}
