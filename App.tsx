/**
 * Sample React Native App
 * https://github.com/facebook/react-native
 *
 * @format
 */

import { useCallback } from 'react';
import { StatusBar, StyleSheet, Text, TextInput, useColorScheme, View } from 'react-native';
import {SafeAreaProvider} from 'react-native-safe-area-context';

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

    const onSubmitEditing = useCallback((event: any) => {
    console.log("Submitted text:", event.nativeEvent);
  }, []);

  return (
    <View style={styles.container}>
      <Text>Example input</Text>
      <TextInput
        style={styles.input}
        onSubmitEditing={onSubmitEditing}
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
