package app.morphe.patches.h1177111

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val AGE_COLLECTION_STATUS = "Lcom/reddit/type/AgeCollectionStatus;"

internal fun Method.referencesType(predicate: (String) -> Boolean): Boolean =
    (implementation?.instructions?.asSequence() ?: emptySequence()).any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        when (reference) {
            is TypeReference -> predicate(reference.type)
            is MethodReference -> predicate(reference.definingClass) ||
                predicate(reference.returnType) ||
                reference.parameterTypes.any { predicate(it.toString()) }
            is FieldReference -> predicate(reference.definingClass) || predicate(reference.type)
            else -> false
        }
    }

private fun Method.referencesField(predicate: (FieldReference) -> Boolean): Boolean =
    (implementation?.instructions?.asSequence() ?: emptySequence()).any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        reference is FieldReference && predicate(reference)
    }

/**
 * A. ShouldDisableNsfwSettingsUseCase.execute() returns Object and delegates to the
 * ShouldDisableNsfwSettingsUseCase$execute$1 continuation after checking AgeCollectionStatus.
 */
object ShouldDisableNsfwSettingsUseCaseFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        val referencesContinuation = method.referencesType { type ->
            type == "Lcom/reddit/domain/settings/usecase/ShouldDisableNsfwSettingsUseCase\$execute\$1;"
        }
        val referencesAgeStatus = method.referencesField { field ->
            field.definingClass == AGE_COLLECTION_STATUS &&
                (field.name == "VERIFIED" || field.name == "NON_GATED")
        }
        referencesContinuation && referencesAgeStatus
    }
)

/**
 * B. Anchor: RequestContext.toString() contains the two stable strings.
 * Its classDef is used to find the constructor.
 */
object RequestContextToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf(
        "RequestContext(over18=",
        ", safeSearchOverride="
    )
)

/**
 * C. Anchor: Over18UserSettingsItem constructor holds the "key_pref_over18" string.
 * Its classDef is used to find the Compose render method.
 */
object Over18UserSettingsItemConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("key_pref_over18")
)

/**
 * D. Over18UserSettingsViewModel event handler: the only single-argument void method.
 */
object Over18UserSettingsViewModelHandleEventFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/agegating/usersettings/Over18UserSettingsViewModel;",
    returnType = "V",
    custom = { method, _ ->
        !method.name.startsWith("<") && method.parameterTypes.size == 1
    }
)

/**
 * E. Over18SettingsChangeCoordinator$change$1.invokeSuspend(Object).
 */
object Over18SettingsChangeCoordinatorFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/agegating/usersettings/Over18SettingsChangeCoordinator\$change\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

/**
 * F. RedditPreferenceRepository$setOver18$2$1.invokeSuspend(Object).
 */
object RedditPreferenceRepositorySetOver18Fingerprint : Fingerprint(
    definingClass = "Lcom/reddit/account/repository/RedditPreferenceRepository\$setOver18\$2\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

/**
 * G. Anchor: BlurNsfwUserSettingsItem constructor holds the "key_pref_blur_nsfw" string.
 * Its classDef is used to find the Compose render method that references UserSettingsSession.
 */
object BlurNsfwUserSettingsItemConstructorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("key_pref_blur_nsfw")
)

/**
 * H. BlurNsfwUserSettingsItem$BlurNsfwSwitch$1$1$1.invokeSuspend(Object).
 */
object BlurNsfwSwitchFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/account/usersettings/BlurNsfwUserSettingsItem\$BlurNsfwSwitch\$1\$1\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

/**
 * I. AccountPreferences getters.
 */
object AccountPreferencesGetOver18Fingerprint : Fingerprint(
    definingClass = "Lcom/reddit/domain/model/AccountPreferences;",
    name = "getOver18",
    returnType = "Z",
    parameters = emptyList()
)

object AccountPreferencesGetSearchIncludeOver18Fingerprint : Fingerprint(
    definingClass = "Lcom/reddit/domain/model/AccountPreferences;",
    name = "getSearchIncludeOver18",
    returnType = "Z",
    parameters = emptyList()
)

object AccountPreferencesGetNoProfanityFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/domain/model/AccountPreferences;",
    name = "getNoProfanity",
    returnType = "Z",
    parameters = emptyList()
)

/**
 * J. Onboarding/auth modal SSO options: contains both the options test tag and the email test tag.
 */
object AuthSsoOptionsFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("onboarding_sso_options", "continue_with_email")
)

/**
 * K. Login/signup SSO button group: contains "sso_button_group" and has the SSO button group signature.
 */
object LoginSsoButtonsFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("sso_button_group"),
    custom = { method, _ ->
        val params = method.parameterTypes.map { it.toString() }
        params.size == 7 &&
            params.count { it == "I" } == 2 &&
            params.count { it == "Lkotlin/jvm/functions/Function0;" } == 2 &&
            params.count { it == "Z" } == 1
    }
)

/**
 * L. Recognized-device sign-in sheet: contains the auth sheet title test tag
 * and references LastAuthMethod.
 */
object RecognizedDeviceAuthFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("auth_sheet_title"),
    custom = { method, _ ->
        method.referencesType { type ->
            type == "Lcom/reddit/auth/login/recognizeddevice/LastAuthMethod;"
        }
    }
)
