package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Closed, app-authored Penpot inspection operations. No model-supplied JavaScript or
 * dynamic argument mapping is accepted by this policy.
 */
object PenpotReadOnlyInspectionPolicy {
    const val MAX_RESPONSE_CHARS = 64 * 1024
    const val MAX_PAGES = 100
    const val MAX_SHAPES = 40
    const val MAX_TOKENS = 30
    const val MAX_LIBRARY_ITEMS = 25
    const val MAX_LIBRARIES = 8

    enum class Operation(val toolName: String, val resultKind: String) {
        FILE_OVERVIEW("nous_penpot_file_overview", "file_overview"),
        LAYER_INVENTORY("nous_penpot_layer_inventory", "layer_inventory"),
        TOKEN_INVENTORY("nous_penpot_token_inventory", "token_inventory"),
        LIBRARY_INVENTORY("nous_penpot_library_inventory", "library_inventory"),
        HIERARCHY_TREE("nous_penpot_hierarchy_tree", "hierarchy_inventory");

        companion object {
            fun fromToolName(value: String): Operation? = entries.firstOrNull { it.toolName == value }
        }
    }

    fun scriptFor(toolName: String): String? = when (Operation.fromToolName(toolName)) {
        Operation.FILE_OVERVIEW -> FILE_OVERVIEW_SCRIPT
        Operation.LAYER_INVENTORY -> LAYER_INVENTORY_SCRIPT
        Operation.TOKEN_INVENTORY -> TOKEN_INVENTORY_SCRIPT
        Operation.LIBRARY_INVENTORY -> LIBRARY_INVENTORY_SCRIPT
        Operation.HIERARCHY_TREE -> HIERARCHY_TREE_SCRIPT
        null -> null
    }

    /** Validate the MCP text envelope and the operation-specific bounded result shape. */
    fun parseResponse(responseText: String, operation: Operation): String {
        if (operation == Operation.HIERARCHY_TREE) {
            return PenpotHierarchyTreePolicy.parseResponse(responseText).json
        }
        require(responseText.length in 1..MAX_RESPONSE_CHARS) {
            "Penpot inspection response is empty or exceeds 64 KiB."
        }
        val envelope = JSONObject(responseText)
        val result = envelope.optJSONObject("result")
            ?: throw IllegalArgumentException("Penpot inspection result is missing.")
        require(result.optString("kind") == operation.resultKind) {
            "Penpot returned an unexpected inspection result type."
        }
        when (operation) {
            Operation.FILE_OVERVIEW -> {
                require(result.optJSONArray("pages") != null) { "Penpot page list is missing." }
                val pages = result.getJSONArray("pages")
                require(pages.length() <= MAX_PAGES) { "Penpot page list exceeds its limit." }
                require(result.optInt("pageCount", -1) >= pages.length()) { "Penpot page count is invalid." }
                validateNamedItems(pages, "page")
            }
            Operation.LAYER_INVENTORY -> {
                val shapes = result.optJSONArray("shapes")
                    ?: throw IllegalArgumentException("Penpot layer list is missing.")
                require(shapes.length() <= MAX_SHAPES) { "Penpot layer list exceeds its limit." }
                for (index in 0 until shapes.length()) {
                    val shape = shapes.getJSONObject(index)
                    requireBoundedString(shape, "id", 128, required = true)
                    requireBoundedString(shape, "name", 128)
                    requireBoundedString(shape, "type", 64, required = true)
                    requireFiniteNumber(shape, "x")
                    requireFiniteNumber(shape, "y")
                    requireFiniteNumber(shape, "width")
                    requireFiniteNumber(shape, "height")
                    requireFiniteNumber(shape, "rotation")
                    requireFiniteNumber(shape, "opacity")
                    requireBoundedString(shape, "parentId", 128)
                    require(shape.optInt("parentIndex", -1) >= -1) { "Penpot parent index is invalid." }
                    val tokens = shape.optJSONObject("tokens")
                    require(tokens == null || tokens.length() <= 4) { "Penpot applied-token map exceeds its limit." }
                }
            }
            Operation.TOKEN_INVENTORY -> {
                val tokens = result.optJSONArray("tokens")
                    ?: throw IllegalArgumentException("Penpot token list is missing.")
                require(tokens.length() <= MAX_TOKENS) { "Penpot token list exceeds its limit." }
                for (index in 0 until tokens.length()) {
                    val token = tokens.getJSONObject(index)
                    val allowedTokenFields = setOf("name", "type", "setName")
                    val keys = token.keys()
                    while (keys.hasNext()) {
                        require(keys.next() in allowedTokenFields) {
                            "Penpot token response contains an unsupported field."
                        }
                    }
                    requireBoundedString(token, "name", 128, required = true)
                    requireBoundedString(token, "type", 64, required = true)
                    requireBoundedString(token, "setName", 128, required = true)
                }
                val libraries = result.optJSONArray("libraries")
                    ?: throw IllegalArgumentException("Penpot token library list is missing.")
                require(libraries.length() <= MAX_LIBRARIES) { "Penpot token library list exceeds its limit." }
                for (index in 0 until libraries.length()) {
                    val library = libraries.getJSONObject(index)
                    requireBoundedString(library, "id", 128, required = true)
                    requireBoundedString(library, "name", 256, required = true)
                }
                require(result.optInt("tokenCount", -1) >= tokens.length()) {
                    "Penpot token count is invalid."
                }
            }
            // HIERARCHY_TREE is returned by the bounded parser above; this branch
            // exists only to keep the enum dispatch exhaustive.
            Operation.HIERARCHY_TREE -> error("Hierarchy responses are parsed before the standard envelope.")
            Operation.LIBRARY_INVENTORY -> {
                val libraries = result.optJSONArray("libraries")
                    ?: throw IllegalArgumentException("Penpot library list is missing.")
                require(libraries.length() <= MAX_LIBRARIES) { "Penpot library list exceeds its limit." }
                for (index in 0 until libraries.length()) {
                    val library = libraries.getJSONObject(index)
                    requireBoundedString(library, "id", 128, required = true)
                    requireBoundedString(library, "name", 256, required = true)
                    validateNamedItems(library.optJSONArray("colors") ?: JSONArray(), "color")
                    validateNamedItems(library.optJSONArray("typographies") ?: JSONArray(), "typography")
                    validateNamedItems(library.optJSONArray("components") ?: JSONArray(), "component")
                    require((library.optJSONArray("colors")?.length() ?: 0) <= MAX_LIBRARY_ITEMS)
                    require((library.optJSONArray("typographies")?.length() ?: 0) <= MAX_LIBRARY_ITEMS)
                    require((library.optJSONArray("components")?.length() ?: 0) <= MAX_LIBRARY_ITEMS)
                }
            }
        }
        return result.toString()
    }

    private fun validateNamedItems(items: JSONArray, kind: String) {
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            requireBoundedString(item, "id", 128, required = true)
            requireBoundedString(item, "name", 256, required = true)
            if (kind == "color") {
                requireBoundedString(item, "path", 256)
                requireBoundedString(item, "color", 32)
                val opacity = item.optDouble("opacity", 1.0)
                require(opacity.isFinite() && opacity in 0.0..1.0) { "Penpot color opacity is invalid." }
            } else if (kind == "typography") {
                listOf("path", "fontFamily", "fontSize", "fontWeight", "fontStyle", "lineHeight", "letterSpacing", "textTransform")
                    .forEach { requireBoundedString(item, it, 256) }
            } else if (kind == "component") {
                requireBoundedString(item, "path", 256)
                requireBoundedString(item, "annotation", 256)
            } else {
                requireBoundedString(item, "name", 256, required = true)
            }
        }
    }

    private fun requireBoundedString(json: JSONObject, key: String, max: Int, required: Boolean = false) {
        if (!json.has(key) || json.isNull(key)) {
            require(!required) { "Penpot inspection field '$key' is missing." }
            return
        }
        val value = json.opt(key)
        require(value is String && value.length <= max) {
            "Penpot inspection field '$key' is invalid or too long."
        }
    }

    private fun requireFiniteNumber(json: JSONObject, key: String) {
        require(json.has(key) && json.opt(key) is Number && json.getDouble(key).isFinite()) {
            "Penpot inspection numeric field '$key' is invalid."
        }
    }

    private const val FILE_OVERVIEW_SCRIPT = """
const file = penpot.currentFile;
const page = penpot.currentPage;
const allPages = file ? file.pages : [];
const pages = allPages.slice(0, 100).map(p => ({
  id: String(p.id || "").slice(0, 128),
  name: String(p.name || "").slice(0, 256)
}));
return {
  kind: "file_overview",
  file: file ? { id: String(file.id || "").slice(0, 128), name: String(file.name || "").slice(0, 256), revision: Number(file.revn) || 0 } : null,
  currentPage: page ? { id: String(page.id || "").slice(0, 128), name: String(page.name || "").slice(0, 256) } : null,
  pageCount: allPages.length,
  pages,
  truncated: allPages.length > pages.length
};
"""

    private const val LAYER_INVENTORY_SCRIPT = """
const page = penpot.currentPage;
if (!page) return { kind: "layer_inventory", page: null, totalShapes: 0, shapes: [], truncated: false };
const rootId = page.root ? page.root.id : null;
const allShapes = penpotUtils.findShapes(() => true, page.root).filter(s => s.id !== rootId);
const shapes = allShapes.slice(0, 40).map(s => {
  const tokenMap = {};
  const sourceTokens = s.tokens || {};
  Object.keys(sourceTokens).slice(0, 4).forEach(k => {
    tokenMap[String(k).slice(0, 48)] = String(sourceTokens[k] || "").slice(0, 64);
  });
  return {
    id: String(s.id || "").slice(0, 128),
    parentId: s.parent && s.parent.id ? String(s.parent.id).slice(0, 128) : null,
    parentIndex: Number.isFinite(s.parentIndex) ? s.parentIndex : -1,
    name: String(s.name || "").slice(0, 128),
    type: String(s.type || "unknown").slice(0, 64),
    x: Number(s.x) || 0, y: Number(s.y) || 0,
    width: Number(s.width) || 0, height: Number(s.height) || 0,
    rotation: Number(s.rotation) || 0,
    visible: !!s.visible, opacity: Number(s.opacity) || 0,
    tokens: tokenMap
  };
});
return {
  kind: "layer_inventory",
  page: { id: String(page.id || "").slice(0, 128), name: String(page.name || "").slice(0, 256) },
  totalShapes: allShapes.length,
  shapes,
  truncated: allShapes.length > shapes.length
};
"""

    private const val TOKEN_INVENTORY_SCRIPT = """
const seenLibraryIds = new Set();
const libraries = [penpot.library.local, ...(penpot.library.connected || [])]
  .filter(lib => {
    if (!lib || typeof lib.id !== "string" || !lib.id || seenLibraryIds.has(lib.id)) return false;
    seenLibraryIds.add(lib.id);
    return true;
  })
  .slice(0, 8);
const catalog = penpotUtils.tokenOverview() || {};
const allSetNames = Object.keys(catalog);
const setNames = allSetNames.slice(0, 100);
const tokens = [];
let totalTokenCount = 0;
setNames.forEach(setName => {
  const types = catalog[setName] || {};
  Object.keys(types).forEach(type => {
    const names = Array.isArray(types[type]) ? types[type] : [];
    totalTokenCount += names.length;
    names.forEach(name => {
      if (tokens.length < 30) tokens.push({
        name: String(name).slice(0, 128),
        type: String(type).slice(0, 64),
        setName: String(setName).slice(0, 128)
      });
    });
  });
});
return {
  kind: "token_inventory",
  libraries: libraries.map(lib => ({
    id: String(lib.id || "").slice(0, 128),
    name: String(lib.name || "").slice(0, 256)
  })),
  tokenCount: totalTokenCount,
  tokens,
  truncated: allSetNames.length > setNames.length || totalTokenCount > tokens.length || tokens.length >= 30 || libraries.length >= 8
};
"""
    /**
     * App-authored, read-only traversal of the active page. shapeStructure(shape, 0)
     * reads documented metadata only; children are traversed here under global caps.
     */
    private const val HIERARCHY_TREE_SCRIPT = """
const MAX_NODES = 60;
const MAX_DEPTH = 4;
const MAX_CHARS = 48 * 1024;
const page = penpot.currentPage;
if (!page || !page.root) throw new Error("Open a Penpot page before inspecting its hierarchy.");
let visited = 0;
let truncated = false;
const bounded = (value, limit, fallback) => {
  const text = value == null ? fallback : String(value);
  const boundedText = text.slice(0, limit);
  return boundedText.trim().length ? boundedText : fallback;
};
const finite = value => Number.isFinite(value) && value >= -10000 && value <= 10000 ? value : undefined;
function visit(shape, depth) {
  if (visited >= MAX_NODES) { truncated = true; return null; }
  visited += 1;
  const meta = penpotUtils.shapeStructure(shape, 0) || {};
  const node = {
    id: bounded(meta.id, 128, ""),
    name: bounded(meta.name, 128, "Unnamed"),
    type: bounded(meta.type, 64, "unknown")
  };
  if (!node.id || !node.type) throw new Error("Penpot returned incomplete shape metadata.");
  if (meta.layout && typeof meta.layout === "object") {
    const layout = { kind: bounded(meta.layout.type, 32, "") };
    if (meta.layout.dir != null) layout.direction = bounded(meta.layout.dir, 32, "");
    ["rowGap", "columnGap"].forEach(key => {
      const value = finite(meta.layout[key]);
      if (value !== undefined) layout[key] = value;
    });
    if (layout.kind) node.layout = layout;
  }
  if (meta.componentInstance && typeof meta.componentInstance === "object") {
    const component = {};
    if (meta.componentInstance.componentId != null) component.id = bounded(meta.componentInstance.componentId, 128, "");
    if (meta.componentInstance.componentName != null) component.name = bounded(meta.componentInstance.componentName, 128, "");
    if (component.id || component.name) node.component = component;
  }
  node.children = [];
  const children = Array.isArray(shape.children) ? shape.children : [];
  if (depth >= MAX_DEPTH && children.length > 0) truncated = true;
  else {
    for (let i = 0; i < children.length; i += 1) {
      if (visited >= MAX_NODES) { truncated = true; break; }
      const child = visit(children[i], depth + 1);
      if (child) node.children.push(child);
    }
  }
  return node;
}
const roots = [];
const pageChildren = Array.isArray(page.root.children) ? page.root.children : [];
for (let i = 0; i < pageChildren.length; i += 1) {
  if (visited >= MAX_NODES) { truncated = true; break; }
  const child = visit(pageChildren[i], 1);
  if (child) roots.push(child);
}
const result = {
  kind: "hierarchy_inventory",
  page: { id: bounded(page.id, 128, ""), name: bounded(page.name, 128, "Unnamed") },
  nodeCount: visited,
  truncated,
  roots
};
let serialized = JSON.stringify({ result });
const byteLength = value => new TextEncoder().encode(value).length;
while (serialized.length > MAX_CHARS || byteLength(serialized) > MAX_CHARS) {
  let cursor = roots;
  while (cursor.length) {
    const last = cursor[cursor.length - 1];
    if (last.children && last.children.length) cursor = last.children;
    else { cursor.pop(); break; }
  }
  truncated = true;
  result.truncated = true;
  const recount = nodes => nodes.reduce((sum, item) => sum + 1 + recount(item.children || []), 0);
  result.nodeCount = recount(roots);
  serialized = JSON.stringify({ result });
}
return result;
""";

    private const val LIBRARY_INVENTORY_SCRIPT = """
const seenLibraryIds = new Set();
const libraries = [penpot.library.local, ...(penpot.library.connected || [])]
  .filter(lib => {
    if (!lib || typeof lib.id !== "string" || !lib.id || seenLibraryIds.has(lib.id)) return false;
    seenLibraryIds.add(lib.id);
    return true;
  })
  .slice(0, 8);
let remainingColors = 25, remainingTypographies = 25, remainingComponents = 25;
const output = libraries.map(lib => {
  const colors = (lib.colors || []).slice(0, remainingColors).map(c => ({
    id: String(c.id || "").slice(0, 128), name: String(c.name || "").slice(0, 128),
    path: String(c.path || "").slice(0, 128),
    color: typeof c.color === "string" ? c.color.slice(0, 32) : null,
    opacity: Number.isFinite(c.opacity) ? c.opacity : 1
  }));
  remainingColors -= colors.length;
  const typographies = (lib.typographies || []).slice(0, remainingTypographies).map(t => ({
    id: String(t.id || "").slice(0, 128), name: String(t.name || "").slice(0, 256),
    path: String(t.path || "").slice(0, 128), fontFamily: String(t.fontFamily || "").slice(0, 128),
    fontSize: String(t.fontSize || "").slice(0, 64), fontWeight: String(t.fontWeight || "").slice(0, 64),
    fontStyle: t.fontStyle == null ? null : String(t.fontStyle).slice(0, 32),
    lineHeight: String(t.lineHeight || "").slice(0, 64), letterSpacing: String(t.letterSpacing || "").slice(0, 64),
    textTransform: t.textTransform == null ? null : String(t.textTransform).slice(0, 32)
  }));
  remainingTypographies -= typographies.length;
  const components = (lib.components || []).slice(0, remainingComponents).map(c => ({
    id: String(c.id || "").slice(0, 128), name: String(c.name || "").slice(0, 256),
    path: String(c.path || "").slice(0, 256),
    annotation: c.annotation == null ? null : String(c.annotation).slice(0, 128)
  }));
  remainingComponents -= components.length;
  return {
    id: String(lib.id || "").slice(0, 128), name: String(lib.name || "").slice(0, 256),
    colors, typographies, components,
    colorCount: (lib.colors || []).length,
    typographyCount: (lib.typographies || []).length,
    componentCount: (lib.components || []).length
  };
});
return { kind: "library_inventory", libraries: output, truncated:
  libraries.length >= 8 || remainingColors === 0 || remainingTypographies === 0 || remainingComponents === 0
};
"""
}
