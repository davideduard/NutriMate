import { useFonts } from "expo-font";
import { Stack } from "expo-router";
import * as SplashScreen from "expo-splash-screen";
import { useEffect } from "react";

// keep the splash screen up until our fonts are ready
SplashScreen.preventAutoHideAsync();

export default function RootLayout() {
  const [loaded] = useFonts({
    "CocoGothic-Light": require("../assets/fonts/CocoGothic-Light_trial.ttf"),
    CocoGothic: require("../assets/fonts/CocoGothic_trial.ttf"),
    "CocoGothic-Bold": require("../assets/fonts/CocoGothic-Bold_trial.ttf"),
  });

  useEffect(() => {
    if (loaded) SplashScreen.hideAsync();
  }, [loaded]);

  if (!loaded) return null;

  return (
    <Stack>
      <Stack.Screen name="index" options={{ headerShown: false }} />
    </Stack>
  );
}
