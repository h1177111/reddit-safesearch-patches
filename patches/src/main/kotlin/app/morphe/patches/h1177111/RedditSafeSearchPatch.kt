package app.morphe.patches.h1177111

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.h1177111.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun removeNthMatchingCall(
    method: MutableMethod,
    description: String,
    occurrence: Int,
    predicate: (MethodReference) -> Boolean
) {
    var count = 0
    val index = method.implementation!!.instructions.indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        val matches = reference != null && predicate(reference)
        if (matches) {
            count++
            count == occurrence
        } else {
            false
        }
    }
    if (index == -1) {
        throw PatchException("$description call was not found")
    }
    method.removeInstruction(index)
}

private fun MethodReference.isSsoButtonItemCall(): Boolean {
    val params = parameterTypes.map { it.toString() }
    return returnType == "V" &&
        params.size == 11 &&
        params[0] == "I" &&
        params[2] == "Ljava/lang/String;" &&
        params[3] == "Lkotlin/jvm/functions/Function0;" &&
        params[4] == "Le8z;" &&
        params[5] == "Z" &&
        params[6] == "Ljava/lang/String;" &&
        params[7] == "Z" &&
        params[8] == "Lbkc;" &&
        params[9] == "I" &&
        params[10] == "I"
}

private fun MethodReference.isRecognizedDeviceAuthMethodRowCall(): Boolean {
    val params = parameterTypes.map { it.toString() }
    return returnType == "V" &&
        params.size == 5 &&
        params[0] == "Lcom/reddit/auth/login/recognizeddevice/LastAuthMethod;" &&
        params[1] == "Lcom/reddit/auth/login/recognizeddevice/LastAuthMethod;" &&
        params[2] == "Landroidx/compose/runtime/internal/a;" &&
        params[3] == "Lbkc;" &&
        params[4] == "I"
}

@Suppress("unused")
val redditSafeSearchPatch = patch(
    name = "Reddit SafeSearch Lock",
    description = "Locks Reddit age gate, NSFW and safe search settings on and removes " +
        "the Google sign-in option. Does not change Link.getOver18(), so feed filtering keeps working.",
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
                const/16 p1, 0x0
                sget-object p2, Lcom/reddit/domain/SafeSearch;->On:Lcom/reddit/domain/SafeSearch;
                sget-object p3, Lcom/reddit/domain/SafeSearch;->On:Lcom/reddit/domain/SafeSearch;
            """
        )

        // C. Remove the "Show mature content" item from the settings list.
        val over18ItemClass = Over18UserSettingsItemConstructorFingerprint.classDef
        val over18AllowedSessions = over18ItemClass.methods.firstOrNull { method ->
            !method.name.startsWith("<") &&
                method.returnType == "Ljava/util/Set;" &&
                method.parameterTypes.isEmpty()
        } ?: throw PatchException("Over18UserSettingsItem allowed-sessions method was not found")

        over18AllowedSessions.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptySet()Ljava/util/Set;
                move-result-object v0
                return-object v0
            """
        )

        over18ItemClass.methods
            .filter { method -> !method.name.startsWith("<") && method.returnType == "V" }
            .forEach { method -> method.addInstructions(0, "return-void") }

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
                move-object/from16 v1, p0
                const/4 v0, 0x0
                iput-boolean v0, v1, Lcom/reddit/agegating/usersettings/Over18SettingsChangeCoordinator${'$'}change${'$'}1;->${'$'}enabled:Z
            """
        )

        // F. Lock RedditPreferenceRepository$setOver18$2$1.$isOver18 to false.
        RedditPreferenceRepositorySetOver18Fingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v1, p0
                const/4 v0, 0x0
                iput-boolean v0, v1, Lcom/reddit/account/repository/RedditPreferenceRepository${'$'}setOver18${'$'}2${'$'}1;->${'$'}isOver18:Z
            """
        )

        // G. Remove the "Blur mature media" item from the settings list.
        val blurNsfwItemClass = BlurNsfwUserSettingsItemConstructorFingerprint.classDef
        val blurNsfwAllowedSessions = blurNsfwItemClass.methods.firstOrNull { method ->
            !method.name.startsWith("<") &&
                method.returnType == "Ljava/util/Set;" &&
                method.parameterTypes.isEmpty()
        } ?: throw PatchException("BlurNsfwUserSettingsItem allowed-sessions method was not found")

        blurNsfwAllowedSessions.addInstructions(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptySet()Ljava/util/Set;
                move-result-object v0
                return-object v0
            """
        )

        blurNsfwItemClass.methods
            .filter { method -> !method.name.startsWith("<") && method.returnType == "V" }
            .forEach { method -> method.addInstructions(0, "return-void") }

        // H. Lock BlurNsfwUserSettingsItem$BlurNsfwSwitch$1$1$1.$newValue to true.
        BlurNsfwSwitchFingerprint.method.addInstructions(
            0,
            """
                move-object/from16 v1, p0
                const/4 v0, 0x1
                iput-boolean v0, v1, Lcom/reddit/account/usersettings/BlurNsfwUserSettingsItem${'$'}BlurNsfwSwitch${'$'}1${'$'}1${'$'}1;->${'$'}newValue:Z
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

        // J. Remove the Google SSO option from the onboarding/auth modal screen.
        // The phone, Google, and email buttons are the three SSO item calls in method order.
        removeNthMatchingCall(
            AuthSsoOptionsFingerprint.method,
            "Auth onboarding Google button",
            2
        ) { reference -> reference.isSsoButtonItemCall() }

        // K. Remove the Google SSO button from the login and signup screens.
        // The Google button is the first SSO item call; phone is the second.
        removeNthMatchingCall(
            LoginSsoButtonsFingerprint.method,
            "Login/signup Google button",
            1
        ) { reference -> reference.isSsoButtonItemCall() }

        // L. Remove the Google row from the recognized-device sign-in sheet.
        removeNthMatchingCall(
            RecognizedDeviceAuthFingerprint.method,
            "Recognized-device Google row",
            1
        ) { reference -> reference.isRecognizedDeviceAuthMethodRowCall() }
    }
}
