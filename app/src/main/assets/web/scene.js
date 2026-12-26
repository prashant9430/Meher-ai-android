/* Meher's voice-mode stage: a real glTF character in three.js.
   Android drives it with MeherStage.set(state, level); nothing else touches it. */
(function () {
  var state = 'idle';
  var level = 0;
  var targetLevel = 0;
  var head = null, neck = null, mouthMeshes = [], smileMeshes = [];
  var t0 = performance.now();

  var scene = new THREE.Scene();
  var camera = new THREE.PerspectiveCamera(26, 1, 0.1, 100);
  camera.position.set(0, 1.45, 1.35);
  camera.lookAt(new THREE.Vector3(0, 1.42, 0));

  var renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
  renderer.setSize(window.innerWidth, window.innerHeight);
  if (THREE.sRGBEncoding !== undefined) renderer.outputEncoding = THREE.sRGBEncoding;
  document.getElementById('stage').appendChild(renderer.domElement);

  var key = new THREE.DirectionalLight(0xffe2b0, 2.1);
  key.position.set(0.6, 1.8, 1.4);
  scene.add(key);
  var rim = new THREE.DirectionalLight(0x9c7bff, 0.9);
  rim.position.set(-1.2, 1.4, -0.8);
  scene.add(rim);
  scene.add(new THREE.HemisphereLight(0xfff0d0, 0x1a1526, 1.1));

  function resize() {
    var w = window.innerWidth, h = window.innerHeight;
    renderer.setSize(w, h);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
  }
  window.addEventListener('resize', resize);
  resize();

  var loader = new THREE.GLTFLoader();
  loader.load('meher3d.glb', function (gltf) {
    var root = gltf.scene;
    root.traverse(function (o) {
      if (o.isMesh) {
        o.frustumCulled = false;
        if (o.morphTargetDictionary) {
          if (o.morphTargetDictionary.mouthOpen !== undefined) mouthMeshes.push(o);
          if (o.morphTargetDictionary.mouthSmile !== undefined) smileMeshes.push(o);
        }
      }
      if (o.name === 'Head' && !head) head = o;
      if (o.name === 'Neck' && !neck) neck = o;
    });
    scene.add(root);
    if (window.MeherBridge && window.MeherBridge.ready) window.MeherBridge.ready();
  }, undefined, function (e) {
    if (window.MeherBridge && window.MeherBridge.failed) window.MeherBridge.failed(String(e));
  });

  function animate() {
    requestAnimationFrame(animate);
    var t = (performance.now() - t0) / 1000;
    targetLevel = state === 'speaking' ? Math.max(level, 0.05) : 0;
    level += (targetLevel - level) * 0.35;

    if (head) {
      var tilt = state === 'thinking' ? 0.10 : 0.02;
      head.rotation.z = Math.sin(t * 0.9) * tilt;
      head.rotation.x = Math.sin(t * 0.7 + 1.2) * 0.02 + (state === 'thinking' ? -0.05 : 0);
    }
    if (neck) {
      neck.rotation.y = Math.sin(t * 0.35) * (state === 'listening' ? 0.10 : 0.04);
    }
    var mouth = state === 'speaking' ? Math.min(1, level * 1.6) : 0;
    var i;
    for (i = 0; i < mouthMeshes.length; i++) {
      var m = mouthMeshes[i];
      m.morphTargetInfluences[m.morphTargetDictionary.mouthOpen] = mouth;
    }
    for (i = 0; i < smileMeshes.length; i++) {
      var s = smileMeshes[i];
      s.morphTargetInfluences[s.morphTargetDictionary.mouthSmile] = state === 'speaking' ? 0.15 : 0.35;
    }
    renderer.render(scene, camera);
  }
  animate();

  window.MeherStage = window.MeherStage || {};
  window.MeherStage.set = function (s, l) {
    state = s || 'idle';
    level = typeof l === 'number' ? l : 0;
  };
})();
