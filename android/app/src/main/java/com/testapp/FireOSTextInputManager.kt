package com.testapp

import android.content.Context
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactContext
import com.facebook.react.bridge.WritableMap
import com.facebook.react.modules.core.DeviceEventManagerModule
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.events.Event
import com.facebook.react.views.textinput.ReactEditText
import com.facebook.react.views.textinput.ReactTextInputManager

/**
 * Subclass of ReactTextInputManager that fixes onSubmitEditing being incorrectly
 * triggered by D-pad navigation keys on FireOS.
 *
 * On FireOS, previous/back keys send IME_ACTION_PREVIOUS (7) which the default
 * ReactTextInputManager treats as a submit action. This manager filters the
 * editor action listener to only fire onSubmitEditing for genuine submit actions.
 *
 * Also emits a "onFireTVPrevious" DeviceEvent when IME_ACTION_PREVIOUS is received,
 * which can be listened to from JS via DeviceEventEmitter.
 */
class FireOSTextInputManager : ReactTextInputManager() {

    override fun addEventEmitters(reactContext: ThemedReactContext, editText: ReactEditText) {
        super.addEventEmitters(reactContext, editText)

        // Replace the OnEditorActionListener set by super with a filtered version
        // that ignores IME_ACTION_PREVIOUS (sent by FireOS for D-pad previous/back).
        editText.setOnEditorActionListener { _: TextView?, actionId: Int, _ ->
            val maskedAction = actionId and EditorInfo.IME_MASK_ACTION

            val isSubmitAction = maskedAction == EditorInfo.IME_ACTION_DONE ||
                maskedAction == EditorInfo.IME_ACTION_GO ||
                maskedAction == EditorInfo.IME_ACTION_SEARCH ||
                maskedAction == EditorInfo.IME_ACTION_SEND ||
                (maskedAction == EditorInfo.IME_ACTION_NEXT && editText.returnKeyType == "next") ||
                (maskedAction == EditorInfo.IME_ACTION_PREVIOUS && editText.returnKeyType == "previous") ||
                actionId == EditorInfo.IME_NULL

            // Emit a JS event for FireOS back/previous keys.
            if (maskedAction == EditorInfo.IME_ACTION_PREVIOUS) {
                (reactContext as? ReactContext)
                    ?.getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                    ?.emit("onFireTVPrevious", Arguments.createMap().apply {
                        putInt("target", editText.id)
                    })
                return@setOnEditorActionListener true
            }

            if (isSubmitAction) {
                val shouldSubmit = editText.shouldSubmitOnReturn()
                val shouldBlur = editText.shouldBlurOnReturn()

                if (shouldSubmit) {
                    val eventDispatcher = UIManagerHelper.getEventDispatcherForReactTag(
                        reactContext, editText.id
                    )
                    eventDispatcher?.dispatchEvent(
                        SubmitEditingEvent(
                            reactContext.surfaceId,
                            editText.id,
                            editText.text.toString(),
                        )
                    )
                }

                if (shouldBlur) {
                    editText.clearFocus()
                    val imm = editText.context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                    imm?.hideSoftInputFromWindow(editText.windowToken, 0)
                }

                val isMultiline = (editText.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                if (shouldBlur || shouldSubmit || !isMultiline) {
                    return@setOnEditorActionListener true
                }

                return@setOnEditorActionListener actionId == EditorInfo.IME_ACTION_NEXT ||
                    actionId == EditorInfo.IME_ACTION_PREVIOUS
            }
            true
        }
    }

    /** Local copy of ReactTextInputSubmitEditingEvent (internal in react-native). */
    private class SubmitEditingEvent(
        surfaceId: Int,
        viewId: Int,
        private val text: String,
    ) : Event<SubmitEditingEvent>(surfaceId, viewId) {
        override fun getEventName(): String = "topSubmitEditing"
        override fun getEventData(): WritableMap =
            Arguments.createMap().apply {
                putInt("target", viewTag)
                putString("text", text)
            }
        override fun canCoalesce(): Boolean = false
    }
}
