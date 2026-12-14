# IBCC Companion · Content and release audit
14 December 2026 · Unofficial preview · No clinical validation

## What the official contents show
The [IBCC contents](https://emcrit.org/ibcc/toc/) display 7 March 2026. This is a contents-page date. It cannot establish individual chapter revision dates.

Counting visible links from Intro through the last addiction medicine entry, restricting to emcrit.org/ibcc/ paths outside the contents page, gives 292 distinct normalized page paths. This count ignores fragments, trailing slash, query string and case. It does not resolve redirects or establish the publisher's canonical chapter count. Some links point to subsections or repeat in different specialties. Counts below include repeats. Other resources include the book introduction, [smartphone setup](https://emcrit.org/pulmcrit/app/), RSS and the IBCC podcast.

| Section | IBCC links | Local chapters |
|---|---:|---:|
| Intro | 2 | 0 |
| Cardiology | 41 | 0 |
| Endocrinology | 7 | 0 |
| Gastroenterology | 22 | 0 |
| Hematology and Oncology | 20 | 0 |
| Infectious Diseases | 29 | 0 |
| Nephrology | 27 | 0 |
| Neurology | 69 | 0 |
| Obstetrics | 4 | 0 |
| Pharmacology | 30 | 0 |
| Pulmonology | 113 | 0 |
| Radiology | 14 | 0 |
| Rheumatology | 6 | 0 |
| Toxicology and Addiction Medicine | 42 | 0 |

**All 292 candidate page paths are missing locally** and depend on the website. The app includes specialty names and a link to the official contents. No chapter catalog was copied. Searchable IBCC chapters, imported images, tables, algorithms, drug passages, warnings, dates and references all total zero. Broken link count unknown. No chapter-by-chapter crawl, subheading inventory, image-to-chapter reconciliation, dose comparison or reference audit was performed.

## Permission and acquisition
[EMCrit terms](https://emcrit.org/policy/tos/) identify Farkas Medical LLC as the IBCC rights holder. The relevant clause reads “Non-commercial research and indexing may be performed with permission.” The separate automated AI-training clause is purpose-specific. Attribution alone does not provide a grant to distribute the book. We found [individual PDF material](https://emcrit.org/wp-content/uploads/2020/02/Vasopressors-EMCrit-Project.pdf) but could not verify a complete authorized archive, ebook, bulk personal export, or permission to integrate the PDFs and illustrations. No chapters were reconstructed from summaries.

### Draft for the [EMCrit contact form](https://emcrit.org/contact/) · unsent

> Please forward this to Josh Farkas or Farkas Medical LLC. May I obtain an authorized full IBCC export for personal, noncommercial clinical pharmacy study on my own Android devices? I would like to store the original chapters, section hierarchy, tables, algorithms, references, revision dates and licensed illustrations locally and build a private full-text and medication index. Is a publisher-supplied archive or authorized automated retrieval method available? Please specify any rate limits, excluded third-party assets, attribution, permitted backup and update methods and whether selected excerpts may be shared privately with an online study assistant. The public source repository and APK will exclude the book unless you grant separate written redistribution rights.

## Implementation limits
- The app consumes a custom structured package. No compatible publisher package has been verified. It cannot turn a website link or a PDF directory into the library.
- Updates compare package metadata and hashes locally. A change can be older. No publisher feed, authenticated publisher signature, independent currency check or automatic stale-content flag exists.
- Drug search uses the same index with quick terms and limited synonyms. It does not identify every generic drug or classify all dosing, safety and monitoring contexts.
- Each block has one nearest heading. The reader does not model arbitrarily nested headings or merged table cells. Long chapters use one view per block. Images are sampled for display. Large chapters can consume substantial memory. Pixel-based progress may shift after reflow. Removed block IDs can leave detached notes. Old image files can persist.
- Annotations use app-private SQLite. Backup JSON is unencrypted and excludes chapter contents. The old PDF database has no migration path. Do not enter patient information.
- Android sharing sends a chosen passage or table and source context to a user-selected app via the system chooser. ChatGPT requires connectivity. Respect source permissions. No API key is needed for sharing.
- Package ID org.personal.ibcclibrary is retained. CI supports a privately supplied Android keystore and credentials via repository secrets. Without those secrets, ephemeral debug signing is used. In-place upgrades, including from the old PDF app, are unverified and may fail. Do not uninstall a previous version with valuable data without a verified backup.
