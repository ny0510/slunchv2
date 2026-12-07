module.exports = {
  project: {
    ios: {},
    android: {},
  },
  // Android loads Pretendard from res/font (MainActivity, through MainApplication.loadPretendard); linking it into Android assets would ship a second copy.
  iosAssets: ['src/assets/fonts'],
  dependencies: {
    'react-native-vector-icons': {
      platforms: {
        ios: null,
      },
    },
  },
};
