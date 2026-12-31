## Tasks for osgi-filestore

Part of feature: **karaf45-jakarta-runtime**

# osgi-filestore (rank 3)

Change `karaf45-jakarta-runtime`. Build and test on JDK 21.

- [x] Apply findings F10 of `findings.md` of `karaf45-jakarta-spike` (archived in the superproject). `patches/osgi-filestore.patch` there shows the way; it is not production code
- [x] Run `python openspec/changes/karaf45-jakarta-runtime/convert-jakarta.py <module>` from the superproject, in a commit of its own (design D2, D3). The script ran first; the separate commit is up to the orchestrator, which does all commits
- [x] Fix what is not mechanical: `Import-Package` ranges, SCR descriptors, library versions, changed APIs
- [x] Existing Pax Exam test passes on Karaf 4.5.1 (test-plan #TP-6)
- [x] Set `<revision>` in `pom.xml` from 1.3.1 to 2.0.0, keep a `-SNAPSHOT` suffix if there is one (design D5)
- [x] The module build passes, with the command from the agent prompt

