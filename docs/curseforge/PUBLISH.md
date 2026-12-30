# Publishing on CurseForge and Modrinth

Everything the forms ask for. The page has to be in English, so this folder has no Portuguese version.

| Field | Value |
|---|---|
| Name | Body Enhancements - Genetic Engineering |
| Summary | Extract amino acids from materials, build proteins and inject them for speed, armor or flight, as far as your genome allows. |
| Description | `PAGE.md`, with the editor set to Markdown |
| Logo | `images/logo.png` (512 x 512) |
| Categories | Technology, Processing, Genetics |
| License | MIT |
| Source | https://github.com/Thomas-Jefersson-Vaz/body-enhancements-genetic-engineering |
| Issues | https://github.com/Thomas-Jefersson-Vaz/body-enhancements-genetic-engineering/issues |
| File | `dist/geneticengineering-neoforge-26.1.2-0.1.1.jar` |
| Release type | Release. CurseForge hides Beta files from most players, who would get the older file instead |
| Game version, loader, Java | 26.1.2, NeoForge, Java 25 |
| Environment | Client and server |
| Relations | JEI and GuideME: optional dependencies |
| Changelog | The 0.1.1 section of `docs/en/CHANGELOG.md` |

**Images:** upload `images/01` to `07` to the project gallery, then replace each `images/...` path in the description with the address CurseForge gives.

## Modrinth

Project: https://modrinth.com/project/body-enhancements-genetic-engineering. **Submitted for review on 2026-12-30, with the AI disclosure on, as Unlisted and without an icon.** Modrinth [usually accepts AI-made projects only as unlisted](https://support.modrinth.com/en/articles/16551575-disclosure-and-usage-of-ai), so do not switch it to Public or upload `logo.png` there. It may be rejected: rule 6.2 of the [content rules](https://modrinth.com/legal/rules) forbids public projects whose contents are "primarily or entirely a product of AI output", and AI-made icons. Never understate the AI use to pass the review.

Same name, summary, license, links, file and changelog, but as Beta. What else differs:

- **Images:** use the addresses of the Modrinth gallery in the description, not the CurseForge ones.
- **Dependencies:** JEI and GuideME, both optional.
- **Tags and content disclosures** unlock only after the first version is uploaded. The disclosures ask about AI: answer that the code, textures and sounds were made with its help.

## Before publishing

- **Name:** "Body Enhancements" is the series, so later mods can follow the same pattern. It also keeps the mod apart from [Mekanism: Genetic Engineering](https://www.curseforge.com/minecraft/mc-mods/mekanism-genetic-engineering), which does not clash with it but has a similar name. The mod id stays `geneticengineering`, because worlds depend on it.
- **AI credit:** the page says the mod was made with the help of an AI assistant. Adjust the wording if needed, but keep it true.
- **Never upload** `geneticengineering-packtest.jar`.
