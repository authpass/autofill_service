package design.codeux.autofill_service

import android.annotation.TargetApi
import android.app.assist.AssistStructure
import android.os.*
import android.view.*
import android.view.autofill.AutofillId
import androidx.annotation.RequiresApi
import org.json.JSONObject

data class WebDomain (val scheme: String?, val domain: String) {
    fun toMap() = mapOf(
        SCHEME to scheme,
        DOMAIN to domain,
    )

    companion object {
        private const val SCHEME = "scheme"
        private const val DOMAIN = "domain"

        fun fromJson(obj: JSONObject) =
            WebDomain(
                scheme = obj.optString(SCHEME),
                domain = obj.optString(DOMAIN, ""),
            )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
class AssistStructureParser(structure: AssistStructure) {

    val autoFillIds = mutableListOf<AutofillId>()
    val allNodes = mutableListOf<AssistStructure.ViewNode>()

    var packageName = HashSet<String>()
    var webDomain = HashSet<WebDomain>()

    val fieldIds =
        mutableMapOf<AutofillInputType, MutableList<MatchedField>>()

    init {
        traverseStructure(structure)
    }

    private fun traverseStructure(structure: AssistStructure) {
        val windowNodes: List<AssistStructure.WindowNode> =
            structure.run {
                (0 until windowNodeCount).map { getWindowNodeAt(it) }
            }

        windowNodes.forEach { windowNode: AssistStructure.WindowNode ->
            windowNode.rootViewNode?.let { traverseNode(it) }
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    private fun traverseNode(viewNode: AssistStructure.ViewNode) {
        allNodes.add(viewNode)
        viewNode.autofillId?.let { autoFillIds.add(it) }
        viewNode.idPackage?.let { idPackage ->
            packageName.add(idPackage)
        }
        viewNode.webDomain?.let { myWebDomain ->
            webDomain.add(
                WebDomain(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        viewNode.webScheme
                    } else {
                        null
                    }, myWebDomain
                )
            )
        }
        viewNode.autofillId?.let { autofillId ->
            AutofillInputType.values().forEach { type ->
                fieldIds.getOrPut(type) { mutableListOf() }.addAll(
                    type.heuristics
                        .filter { viewNode.autofillType != View.AUTOFILL_TYPE_NONE }
                        .filter { it.predicate(viewNode, viewNode) }
                        .map { MatchedField(it, autofillId) }
                )
            }
        }

        val children: List<AssistStructure.ViewNode>? =
            viewNode.run {
                (0 until childCount).map { getChildAt(it) }
            }

        children?.forEach { childNode: AssistStructure.ViewNode ->
            traverseNode(childNode)
        }
    }
}
