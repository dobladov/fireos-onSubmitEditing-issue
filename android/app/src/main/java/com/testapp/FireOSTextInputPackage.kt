package com.testapp

import com.facebook.react.ReactPackage
import com.facebook.react.ViewManagerOnDemandReactPackage
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.uimanager.ViewManager

/**
 * Package that registers FireOSTextInputManager as the view manager for
 * "AndroidTextInput", replacing the default ReactTextInputManager.
 *
 * Implements ViewManagerOnDemandReactPackage so that Fabric's lazy resolution
 * finds our manager before MainReactPackage. Must be added before
 * MainReactPackage in the package list.
 */
class FireOSTextInputPackage : ReactPackage, ViewManagerOnDemandReactPackage {
    override fun createNativeModules(reactContext: ReactApplicationContext): List<NativeModule> =
        emptyList()

    override fun createViewManagers(reactContext: ReactApplicationContext): List<ViewManager<*, *>> =
        listOf(FireOSTextInputManager())

    override fun getViewManagerNames(reactContext: ReactApplicationContext): Collection<String> =
        listOf("AndroidTextInput")

    override fun createViewManager(
        reactContext: ReactApplicationContext,
        viewManagerName: String,
    ): ViewManager<in Nothing, in Nothing>? =
        if (viewManagerName == "AndroidTextInput") {
            @Suppress("UNCHECKED_CAST")
            FireOSTextInputManager() as ViewManager<in Nothing, in Nothing>
        } else {
            null
        }
}
