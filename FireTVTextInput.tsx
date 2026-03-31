import { TextInput, type TextInputProps, DeviceEventEmitter, Platform } from 'react-native';
import { forwardRef, useEffect, useRef } from 'react';

type FireTVTextInputProps = TextInputProps & {
  onPrevious?: (event: { target: number }) => void;
};

/**
 * TextInput wrapper that supports an `onPrevious` callback on FireTV.
 * Fires when the user presses the previous/back key on the FireTV remote.
 */
const FireTVTextInput = forwardRef<TextInput, FireTVTextInputProps>(
  ({ onPrevious, ...rest }, ref) => {
    const innerRef = useRef<TextInput>(null);
    const callbackRef = useRef(onPrevious);
    callbackRef.current = onPrevious;

    useEffect(() => {
      if (Platform.OS !== 'android' || !callbackRef.current) return;

      const subscription = DeviceEventEmitter.addListener(
        'onFireTVPrevious',
        (event: { target: number }) => {
          callbackRef.current?.(event);
        },
      );
      return () => subscription.remove();
    }, []);

    return <TextInput ref={ref ?? innerRef} {...rest} />;
  },
);

FireTVTextInput.displayName = 'FireTVTextInput';

export default FireTVTextInput;
