package app.morphe.patches.h1177111

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.h1177111.shared.Constants.COMPATIBILITY_REDDIT

@Suppress("unused")
val redditSafeSearchPatch = patch(
    name = "Reddit SafeSearch Lock",
    description = "Locks Reddit age gate, NSFW and safe search settings on. " +
        "Does not change Link.getOver18(), so feed filtering keeps working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        // A. ShouldDisableNsfwSettingsUseCase: always report that NSFW settings must stay disabled.
        ShouldDisableNsfwSettingsUseCaseFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """
        )

        // B. RequestContext: force over18 = false and both SafeSearch values to On.
        val requestContextConstructor = RequestContextToStringFingerprint.classDef.methods.firstOrNull { method ->
            method.name == "<init>" &&
                method.parameterTypes.map { it.toString() } == listOf(
                    "Z",
                    "Lcom/reddit/domain/SafeSearch;",
                    "Lcom/reddit/domain/SafeSearch;",
                    "Lcom/reddit/type/AgeCollectionStatus;"
                )
        } ?: throw PatchException("RequestContext constructor was not found")

        requestContextConstructor.addInstructions(
            0,
            """
                const/4 p1, 0x0
                sget-object p2, Lcom/reddit/domain/SafeSearch;->On:Lcom/reddit/domain/SafeSearch;
                sget-object p3, Lcom/reddit/domain/SafeSearch;->On:Lcom/reddit/domain/SafeSearch;
            """
        )

        // C. Hide the "Show mature content (I'm over 18)" row.
        val over18ItemRenderMethod = Over18UserSettingsItemConstructorFingerprint.classDef.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 3 &&
                method.parameterTypes[2].toString() == "I"
        } ?: throw PatchException("Over18UserSettingsItem render method was not found")

        over18ItemRenderMethod.addInstructions(
            0,
            """
                return-void
            """
        )

        // D. Neuter the over 18 settings event handler.
        Over18UserSettingsViewModelHandleEventFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // E. Lock Over18SettingsChangeCoordinator$change$1.$enabled to false.
        Over18SettingsChangeCoordinatorFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                iput-boolean v0, p0, Lcom/reddit/agegating/usersettings/Over18SettingsChangeCoordinator${'$'}change${'$'}1;->${'$'}enabled:Z
            """
        )

        // F. Lock RedditPreferenceRepository$setOver18$2$1.$isOver18 to false.
        // Insert after instruction 0 (move-object/from16 v0, p0).
        RedditPreferenceRepositorySetOver18Fingerprint.method.addInstructions(
            1,
            """
                const/4 v1, 0x0
                iput-boolean v1, v0, Lcom/reddit/account/repository/RedditPreferenceRepository${'$'}setOver18${'$'}2${'$'}1;->${'$'}isOver18:Z
            """
        )

        // G. Hide the "Blur NSFW images" row.
        val blurNsfwItemRenderMethod = BlurNsfwUserSettingsItemConstructorFingerprint.classDef.methods.firstOrNull { method ->
            method.returnType == "V" &&
                method.parameterTypes.size == 3 &&
                method.parameterTypes[2].toString() == "I" &&
                method.referencesType { type ->
                    type == "Lcom/reddit/settings/usersettings/UserSettingsSession;"
                }
        } ?: throw PatchException("BlurNsfwUserSettingsItem render method was not found")

        blurNsfwItemRenderMethod.addInstructions(
            0,
            """
                return-void
            """
        )

        // H. Lock BlurNsfwUserSettingsItem$BlurNsfwSwitch$1$1$1.$newValue to true.
        BlurNsfwSwitchFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                iput-boolean v0, p0, Lcom/reddit/account/usersettings/BlurNsfwUserSettingsItem${'$'}BlurNsfwSwitch${'$'}1${'$'}1${'$'}1;->${'$'}newValue:Z
            """
        )

        // I. Lock AccountPreferences getters.
        AccountPreferencesGetOver18Fingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        AccountPreferencesGetSearchIncludeOver18Fingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        AccountPreferencesGetNoProfanityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )
    }
}
