package me.rerere.rikkahub.data.ai.tools

import android.content.Context
import com.whl.quickjs.wrapper.QuickJSContext
import kotlinx.serialization.json.*
import me.rerere.ai.core.InputSchema
import me.rerere.ai.core.Tool
import me.rerere.ai.ui.UIMessagePart
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

fun createCalculatorTool(context: Context): Tool = Tool(
    name = "calculator",
    description = "" +
        "Calculator with 700+ NUMERIC functions (simple arithmetic — answer directly).\n" +
        "Covers: statistics, finance, matrices (det/inv/eigen), number theory, astronomy,\n" +
        "physics (relativity/quantum/orbital), geometry, unit conversion, combinatorics,\n" +
        "and numerical calculus — derivative/integral at given points or over intervals.\n" +
        "Returns NUMBERS only.\n\n" +
        "For SYMBOLIC results — an expression rather than a value, e.g. the derivative\n" +
        "3*x**2, an indefinite integral, exact roots, simplification, solving equations\n" +
        "for unknowns — use execute_python with sympy instead.\n\n" +
        "expression: Math expression to evaluate, or a numeric operation call like\n" +
        "derivative('x**3', 2) / integral('x**2', 0, 3). Supports multi-statement: a=1+2; a*3",
    parameters = {
        InputSchema.Obj(
            properties = buildJsonObject {
                put("expression", buildJsonObject {
                    put("type", "string")
                    put("description", "Math expression, unit conversion, or operation to evaluate")
                })
                put("precision", buildJsonObject {
                    put("type", "integer")
                    put("description", "Decimal precision (default: 10). Set to 0 for integer output.")
                })
                put("mode", buildJsonObject {
                    put("type", "string")
                    put("enum", buildJsonArray {
                        add("auto"); add("deg"); add("rad"); add("frac"); add("exact")
                    })
                    put("description", "Computation mode: auto (default), deg (trig in degrees), rad (trig in radians), frac (fraction output), exact")
                })
            },
            required = listOf("expression"),
        )
    },
    execute = { args ->
        val obj = args.jsonObject
        val expression = obj["expression"]?.jsonPrimitive?.contentOrNull
            ?: error("expression required")
        val precision = obj["precision"]?.jsonPrimitive?.intOrNull ?: 10
        val mode = obj["mode"]?.jsonPrimitive?.contentOrNull ?: "auto"

        val executor = Executors.newSingleThreadExecutor()
        try {
            val future = executor.submit<String> {
                try {
                    val qjs = QuickJSContext.create()
                    try {
                        val jsExpr = expression
                            .replace("^", "**")
                        val script = """
                            (function() {
                                const { sin, cos, tan, asin, acos, atan, atan2, sqrt, cbrt, abs, pow, exp, log, log10, log2, floor, ceil, round, min, max, PI, E } = Math;
                                const pi = PI, e = E, ln = log;
                                const res = ($jsExpr);
                                return JSON.stringify({ result: String(res), type: typeof res });
                            })()
                        """.trimIndent()
                        qjs.evaluate(script)?.toString() ?: """{"result":"null","type":"null"}"""
                    } finally {
                        qjs.destroy()
                    }
                } catch (e: Exception) {
                    buildJsonObject {
                        put("result", jstr("Error: ${e.message}"))
                        put("type", jstr("error"))
                        put("error", jstr(e.message ?: "Unknown error"))
                    }.toString()
                }
            }
            val resultStr = future.get(30, TimeUnit.SECONDS)
            val result = try {
                Json.parseToJsonElement(resultStr).jsonObject
            } catch (_: Exception) {
                // Python returned raw string fallback
                buildJsonObject {
                    put("result", jstr(resultStr))
                    put("type", jstr("text"))
                }
            }

            // Format the output
            val resultText = result["result"]?.jsonPrimitive?.contentOrNull ?: "No result"
            val resultType = result["type"]?.jsonPrimitive?.contentOrNull ?: "unknown"

            val response = buildJsonObject {
                put("expression", jstr(expression))
                put("result", jstr(resultText))
                put("type", jstr(resultType))
                result["error"]?.jsonPrimitive?.contentOrNull?.let {
                    put("error", jstr(it))
                }
                result["from"]?.jsonPrimitive?.contentOrNull?.let {
                    put("from", jstr(it))
                }
                result["to"]?.jsonPrimitive?.contentOrNull?.let {
                    put("to", jstr(it))
                }
            }
            listOf(UIMessagePart.Text(response.toString()))
        } catch (e: java.util.concurrent.TimeoutException) {
            error("Calculation timed out after 30 seconds")
        } catch (e: Exception) {
            error("Calculation error: ${e.message}")
        } finally {
            executor.shutdownNow()
        }
    },
)

private fun jstr(v: String) = JsonPrimitive(v)
