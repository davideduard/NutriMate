import { StyleSheet, Text, View } from "react-native";

export default function Index() {
  return (
    <View style={styles.container}>
      <View style={styles.header}>
        <View style={[styles.circle, styles.top_circle]}></View>
        <Text style={styles.heading}>NurtiMate</Text>
        <Text style={styles.text}>
          Your First AI-Powered {"\n"}Fitness Companion
        </Text>
      </View>

      <View style={[styles.circle, styles.bottom_circle]}></View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    backgroundColor: "#E5E3D5",
    flex: 1,
    position: "relative",
    justifyContent: "center",
    alignItems: "center",
  },

  header: {
    flex: 1,
    alignSelf: "stretch", // span full width so the absolute circle pins to the real edge
    alignItems: "center",
    position: "relative",
    justifyContent: "space-between",
    top: 0,
  },

  circle: {
    backgroundColor: "#569E3D",
    width: 380,
    height: 380,
    borderRadius: 350,
    position: "absolute",
  },

  heading: {
    position: "absolute",
    top: 100,
    left: 30,
    fontSize: 30,
    fontFamily: "CocoGothic",
    letterSpacing: 1.5,
  },

  text: {
    position: "absolute",
    top: 150,
    left: 30,
    fontSize: 15,
    fontFamily: "CocoGothic-Light",
    letterSpacing: 1.5,
  },

  bottom_circle: {
    bottom: -190,
    left: -190,
  },

  top_circle: {
    top: -190,
    right: -190,
  },
});
