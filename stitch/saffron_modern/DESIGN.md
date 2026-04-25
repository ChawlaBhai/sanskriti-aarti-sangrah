# Design System Strategy: Saffron Modern

## 1. Overview & Creative North Star: "The Digital Sanctuary"
This design system moves away from the cluttered, high-contrast aesthetic typical of devotional apps. Our Creative North Star is **"The Digital Sanctuary"**—an experience that feels as serene and premium as a high-end editorial magazine, yet as warm and welcoming as a home altar.

To break the "template" look, we reject rigid, boxed-in grids. Instead, we use **Intentional Asymmetry** and **Tonal Layering**. Imagine a physical space where light filters through a window; elements should feel like they are floating or resting on soft surfaces rather than being trapped in containers. We prioritize breathing room (white space) to allow the sacred texts to "breathe," using the `notoSerif` for an authoritative, timeless voice and `manrope` for modern clarity.

---

## 2. Colors & Tonal Depth
Our palette is rooted in the sacred Saffron, but we treat it with sophisticated restraint to avoid visual fatigue.

### The "No-Line" Rule
**Prohibit 1px solid borders for sectioning.** Conventional dividers create visual noise that disrupts serenity. Instead, boundaries are defined by:
- **Background Shifts:** A `surface-container-low` (#f4f3f2) section sitting on a `surface` (#faf9f8) background.
- **Soft Shadows:** Using a 4% opacity tint of `on-surface-variant` rather than grey.

### Surface Hierarchy & Nesting
Treat the UI as a series of physical layers. 
- Use `surface-container-lowest` (#ffffff) for the most prominent content cards.
- Place these cards atop a `surface-container` (#eeeeed) or `surface-container-low` (#f4f3f2) background to create organic depth without structural lines.

### Glass & Gradient (The "Soul" Rule)
To provide a premium feel, use Glassmorphism for floating navigation bars or header overlays. 
- **Effect:** Use `surface` (#faf9f8) at 80% opacity with a 12px backdrop-blur. 
- **Gradients:** For main CTAs, use a subtle linear gradient from `primary` (#8f4e00) to `primary_container` (#ff9933). This adds a "glow" effect reminiscent of a lit diya.

---

## 3. Typography: Editorial Elegance
The contrast between the "Sanskrit-inspired" serif and the technical sans-serif creates a bridge between tradition and the modern day.

*   **Display & Headlines (`notoSerif`):** Use these for Aartis, Mantras, and Diety names. The generous `display-lg` (3.5rem) should be used with `primary` (#8f4e00) to act as a visual anchor.
*   **Body & Titles (`manrope`):** Used for instructions, descriptions, and UI controls. `body-lg` (1rem) is our standard for readability during prayer.
*   **Leading:** For long-form Aartis, increase line-height to 1.6x to ensure the eye doesn't lose its place during chanting.

---

## 4. Elevation & Depth: The Layering Principle
We convey hierarchy through **Tonal Layering** rather than shadows whenever possible.

*   **The Layering Principle:** Place a `surface-container-lowest` card on a `surface-container-low` section. This creates a soft, natural lift.
*   **Ambient Shadows:** If an element must "float" (like a Play button), use a shadow with a 24px blur and 6% opacity, tinted with `on-surface-variant` (#554336). 
*   **Ghost Borders:** If a border is required for accessibility, use the `outline-variant` (#dbc2b0) at **15% opacity**. Never use 100% opaque borders.
*   **Mandal Textures:** Apply subtle, low-contrast Mandala patterns as background watermarks using `surface-variant` at 5% opacity. They should be felt, not seen.

---

## 5. Components

### Buttons
*   **Primary:** A pill-shaped (`full` roundedness) button using the Saffron gradient (`primary` to `primary_container`). Text should be `on-primary` (#ffffff).
*   **Tertiary:** No background or border. Use `primary` (#8f4e00) text with `title-sm` weighting.

### Cards & Lists
*   **The Divider Ban:** Strictly forbid `<hr>` lines. Use `spacing-6` (2rem) of vertical white space or a shift from `surface` to `surface-container-low` to separate Aarti categories.
*   **Aarti Cards:** Use `surface-container-lowest` with an `xl` (1.5rem) corner radius. Add a subtle `tertiary_container` (#deaa00) accent on the left edge (4px width) to indicate the "Category Color."

### Input Fields
*   **Style:** Minimalist. No bottom line or box. Use a `surface-container-high` background with `md` (0.75rem) roundedness. 
*   **Focus State:** A subtle "glow" using 20% opacity of the `primary` color as an outer shadow.

### Specialized Components
*   **Chant Counter:** A large, circular glassmorphic container with a `display-md` number in the center. Use a soft `primary_container` glow to indicate a "tap."
*   **Lyric Scroller:** A high-editorial text view where the "current line" is in `headline-md` (`notoSerif`) and inactive lines fade to 30% opacity `on-surface-variant`.

---

## 6. Do's and Don'ts

### Do
*   **Do** use `spacing-8` or `spacing-10` for top-level margins to create an "expensive" feel.
*   **Do** use asymmetrical image placements (e.g., a deity image bleeding off the right edge of the screen).
*   **Do** use "Surface-on-Surface" transitions for sectioning instead of lines.

### Don't
*   **Don't** use pure black (#000000). Use `on-surface` (#1a1c1c) for all text to keep the vibe "warm."
*   **Don't** use sharp corners. Use `lg` (1rem) or `xl` (1.5rem) to maintain the "family-friendly" softness.
*   **Don't** clutter the screen with icons. Use icons only when they provide a clear functional path; otherwise, let the typography lead.