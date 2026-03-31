/**
 * Sample React Native App
 * https://github.com/facebook/react-native
 *
 * @format
 */

import { useCallback, useRef } from 'react';
import { Keyboard, StatusBar, StyleSheet, Text, TextInput, useColorScheme, View } from 'react-native';
import {SafeAreaProvider} from 'react-native-safe-area-context';
import FireTVTextInput from './FireTVTextInput';

function App() {
  const isDarkMode = useColorScheme() === 'dark';

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
      <AppContent />
    </SafeAreaProvider>
  );
}

function AppContent() {
  const firstInputRef = useRef<TextInput>(null);
  const secondInputRef = useRef<TextInput>(null);

  const onSubmitEditingFirst = useCallback(() => {
    secondInputRef.current?.focus();
  }, []);

  const onPreviousFirst = useCallback(() => {
    Keyboard.dismiss();
  }, []);

  const onSubmitEditingSecond = useCallback((event: any) => {
    console.log("Submitted text:", event.nativeEvent);
  }, []);

  const onPreviousSecond = useCallback(() => {
    firstInputRef.current?.focus();
  }, []);

  return (
    <View style={styles.container}>
      <Text>First input</Text>
      <FireTVTextInput
        ref={firstInputRef}
        style={styles.input}
        onSubmitEditing={onSubmitEditingFirst}
        onPrevious={onPreviousFirst}
      />
      <Text>Second input</Text>
      <FireTVTextInput
        ref={secondInputRef}
        style={styles.input}
        onSubmitEditing={onSubmitEditingSecond}
        onPrevious={onPreviousSecond}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: 'white',
  },
  input: {
    borderWidth: 1,
    borderColor: "tomato",
    padding: 10,
    width: "50%",
  }
});

export default App;
