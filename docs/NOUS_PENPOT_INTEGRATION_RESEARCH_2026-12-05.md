# NOUS Penpot Integration Research — Hosted, No-Install Path

**Research date:** December 5, 2026  
**Purpose:** Determine whether Penpot can support NOUS GUI exploration without asking the owner to install software locally.

## Finding

Penpot provides an official hosted editor and a hosted remote Model Context Protocol (MCP) server. The owner does not need to self-host Penpot or run a local MCP server to use this route. The remote MCP service is hosted by Penpot; a compatible MCP client is still required.

- Hosted editor: https://design.penpot.app/
- Official MCP instructions: https://help.penpot.app/mcp/
- Current Penpot MCP documentation: https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md
- Penpot design platform source: https://github.com/penpot/penpot

## Hosted remote MCP workflow

The current official instructions describe this flow:

1. Add the remote endpoint `https://design.penpot.app/mcp/stream` to a compatible MCP client.
2. Authenticate through Penpot's browser authorization flow and approve the client.
3. Open the target design file in Penpot.
4. In that file's toolbar, choose MCP → Connect.
5. Start with read-only operations (list, inspect, analyze) before making design edits.

The file connection is a separate step. Authorizing the client alone does not automatically grant it access to every open design file.

If a client cannot use Penpot's sign-in/OAuth flow, Penpot also documents a key-based URL. The MCP key is a credential: it must be stored securely and must never be copied into chat messages, repository files, screenshots, diagnostics or source code.

## What this ChatGPT workspace can currently do

The connected tool inventory contains GitHub, Figma, Canva, MagicPath and tldraw capabilities, but no Penpot-specific connector or general remote-MCP configuration control. Therefore this session cannot currently call Penpot MCP tools or directly manipulate the hosted canvas. Penpot source code on GitHub is not equivalent to a live connected design workspace.

The practical alternatives are:

- Use Penpot's hosted editor and share a file/export when a compatible design-inspection route is available.
- Use a separate MCP-capable client that supports remote HTTP MCP and authorize it directly with Penpot.
- Continue preparing portable SVG, CSS/JSON design tokens, component inventories and responsive layout specifications here; these can be imported or recreated in Penpot.
- Continue mockup exploration in the already connected design tools without modifying NOUS production UI.

No Penpot account was authenticated, no MCP key was requested or stored, and no design file was modified by this research.

## Android adaptive UI research implications

For NOUS, adaptive layout should be based on available window size rather than device labels such as phone/tablet. Android's window size classes distinguish compact, medium, expanded, large and extra-large widths and can change at runtime with rotation, split-screen, fold/unfold and window resizing.

Recommended NOUS design tokens and responsive behavior:

- Compact: single-column chat-first layout; tools appear contextually and secondary navigation stays compact.
- Medium: retain the conversation as the anchor; allow a collapsible contextual rail or two-pane mode when useful.
- Expanded and above: use a stable conversation pane plus optional task/context workspace; preserve clear focus and avoid turning every screen into a dashboard.
- Keep touch targets, text scaling, TalkBack semantics and reduced-motion behavior independent of layout class.
- Layout adaptation is presentation-only and cannot alter provider eligibility, permissions, paid-use authorization or owner approvals.

## Evidence classification

- **Verified fact:** Penpot's official help and repository documentation describe a hosted remote MCP endpoint and explicit per-file MCP connection.
- **Verified fact:** Penpot's hosted route does not require the user to operate a local MCP server.
- **Verified limitation:** This ChatGPT session's available connected tools do not expose a Penpot connector or arbitrary remote-MCP registration.
- **Recommendation:** Keep Penpot optional and use portable design artifacts until a supported connector is available.
- **Not done:** No direct Penpot canvas read/write, no Penpot MCP authorization, and no production GUI changes.

## Sources

- Penpot Help Center, “Penpot MCP server”: https://help.penpot.app/mcp/
- Penpot repository, MCP documentation: https://github.com/penpot/penpot/blob/develop/docs/mcp/index.md
- Penpot repository: https://github.com/penpot/penpot
- Android Developers, “Use window size classes”: https://developer.android.com/develop/ui/compose/layouts/adaptive/window-size-classes

