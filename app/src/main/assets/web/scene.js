/* Meher's voice-mode stage: a real glTF character in three.js.
   Android drives it with MeherStage.set(state, level).
   Every failure path reports back to MeherAndroid so the app can show the
   reason instead of an empty panel. */
(function () {
  var state = 'idle';
  var level = 0;
  var targetLevel = 0;
  var head = null, neck = null, mouthMeshes = [], smileMeshes = [];
  var t0 = performance.now();
  var reported = false;
  var frames = 0;

  function bridge(name, arg) {
    try {
      if (window.MeherAndroid && window.MeherAndroid[name]) window.MeherAndroid[name](arg || '');
    } catch (e) { /* bridge missing: nothing else to do */ }
  }
  function fail(msg) {
    if (reported) return;
    reported = true;
    bridge('failed', String(msg).slice(0, 300));
  }
  window.onerror = function (message, source, line) {
    fail('JS: ' + message + ' @' + line);
    return false;
  };
  window.addEventListener('unhandledrejection', function (e) {
    fail('promise: ' + (e.reason && e.reason.message ? e.reason.message : e.reason));
  });

  function webglAvailable() {
    try {
      var c = document.createElement('canvas');
      var gl = c.getContext('webgl2') || c.getContext('webgl') || c.getContext('experimental-webgl');
      return !!gl;
    } catch (e) { return false; }
  }


  /* ---- 2D fallback orb -------------------------------------------------
     If WebGL is missing or the glTF cannot load, the stage must still be
     alive: a drawn orb with a gold ring, breathing with the voice level.
     It reports 'fallback' (a note, not an error) and then 'frame', so the
     app shows an animated stage instead of a still portrait. */
  var usingFallback = false;
  function start2DFallback(reason) {
    if (usingFallback) return;
    usingFallback = true;
    bridge('fallback', String(reason).slice(0, 200));
    var host = document.getElementById('stage');
    host.innerHTML = '';
    var cv = document.createElement('canvas');
    cv.style.position = 'absolute';
    cv.style.inset = '0';
    cv.style.width = '100%';
    cv.style.height = '100%';
    host.appendChild(cv);
    var ctx = cv.getContext('2d');
    var dpr = Math.min(window.devicePixelRatio || 1, 2);

    function fit() {
      cv.width = Math.max(1, host.clientWidth) * dpr;
      cv.height = Math.max(1, host.clientHeight) * dpr;
    }
    fit();
    window.addEventListener('resize', fit);
    var start = performance.now();
    var frameNo = 0;

    function draw() {
      requestAnimationFrame(draw);
      var w = cv.width, h = cv.height;
      var t = (performance.now() - start) / 1000;
      targetLevel = state === 'speaking' ? Math.max(level, 0.08) : 0;
      level += (targetLevel - level) * 0.3;
      var cx = w / 2, cy = h * 0.5;
      var r = Math.min(w, h) * 0.20 * (1 + level * 0.10 + Math.sin(t * 1.6) * 0.015);
      ctx.clearRect(0, 0, w, h);

      var halo = ctx.createRadialGradient(cx, cy, r * 0.2, cx, cy, r * 2.6);
      halo.addColorStop(0, 'rgba(176,107,255,' + (0.34 + level * 0.22) + ')');
      halo.addColorStop(0.55, 'rgba(108,63,176,0.16)');
      halo.addColorStop(1, 'rgba(10,6,22,0)');
      ctx.fillStyle = halo;
      ctx.fillRect(0, 0, w, h);

      // breathing core
      var core = ctx.createRadialGradient(cx - r * 0.3, cy - r * 0.35, r * 0.1, cx, cy, r);
      core.addColorStop(0, 'rgba(255,241,214,0.98)');
      core.addColorStop(0.45, 'rgba(214,150,255,0.92)');
      core.addColorStop(1, 'rgba(74,32,132,0.92)');
      ctx.beginPath();
      ctx.arc(cx, cy, r, 0, Math.PI * 2);
      ctx.fillStyle = core;
      ctx.fill();

      // gold orbit rings
      for (var k = 0; k < 2; k++) {
        var rot = t * (k === 0 ? 0.5 : -0.34) + k;
        ctx.save();
        ctx.translate(cx, cy);
        ctx.rotate(rot);
        ctx.scale(1, 0.32);
        ctx.beginPath();
        ctx.arc(0, 0, r * (1.5 + k * 0.28), 0, Math.PI * 2);
        ctx.lineWidth = (k === 0 ? 3 : 2) * dpr;
        var grad = ctx.createLinearGradient(-r * 2, 0, r * 2, 0);
        grad.addColorStop(0, 'rgba(241,203,123,0.05)');
        grad.addColorStop(0.5, 'rgba(241,203,123,0.85)');
        grad.addColorStop(1, 'rgba(241,203,123,0.05)');
        ctx.strokeStyle = grad;
        ctx.stroke();
        ctx.restore();
      }

      // sparkles
      for (var i = 0; i < 26; i++) {
        var a = i * 2.399 + t * 0.25;
        var rr = r * (1.25 + ((i * 37) % 60) / 100);
        var x = cx + Math.cos(a) * rr;
        var y = cy + Math.sin(a) * rr * 0.72;
        var s = 1.2 + ((i * 13) % 5) * 0.5;
        ctx.globalAlpha = 0.25 + 0.35 * (0.5 + 0.5 * Math.sin(t * 2 + i));
        ctx.fillStyle = i % 3 === 0 ? '#f1cb7b' : '#c9a3ff';
        ctx.beginPath();
        ctx.arc(x, y, s * dpr, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.globalAlpha = 1;
      frameNo++;
      if (frameNo === 3) bridge('frame', 'ok');
    }
    draw();
  }

  if (!webglAvailable()) {
    start2DFallback('WebGL is not available in this WebView');
    return;
  }
  if (typeof THREE === 'undefined') {
    start2DFallback('three.js did not load');
    return;
  }

  var scene, camera, renderer;
  try {
    scene = new THREE.Scene();
    camera = new THREE.PerspectiveCamera(26, 1, 0.1, 100);
    camera.position.set(0, 1.45, 1.35);
    camera.lookAt(new THREE.Vector3(0, 1.42, 0));
    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.5));
    if (THREE.sRGBEncoding !== undefined) renderer.outputEncoding = THREE.sRGBEncoding;
    document.getElementById('stage').appendChild(renderer.domElement);
  } catch (e) {
    start2DFallback('renderer: ' + (e && e.message ? e.message : e));
    return;
  }

  var key = new THREE.DirectionalLight(0xffe2b0, 2.4);
  key.position.set(0.6, 1.9, 1.4);
  scene.add(key);
  var fill = new THREE.DirectionalLight(0x9c7bff, 1.0);
  fill.position.set(-1.2, 1.4, -0.6);
  scene.add(fill);
  scene.add(new THREE.HemisphereLight(0xfff0d0, 0x241c33, 1.4));

  function resize() {
    var host = document.getElementById('stage');
    var w = host.clientWidth || window.innerWidth || 1;
    var h = host.clientHeight || window.innerHeight || 1;
    renderer.setSize(w, h, false);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
  }
  window.addEventListener('resize', resize);
  setTimeout(resize, 50);
  setTimeout(resize, 400);

  var loader = new THREE.GLTFLoader();
  loader.load('meher3d.glb', function (gltf) {
    try {
      var root = gltf.scene;
      var box = new THREE.Box3().setFromObject(root);
      var size = new THREE.Vector3();
      box.getSize(size);
      var height = size.y || 1.7;
      // frame the upper body regardless of the model's own scale
      camera.position.set(0, height * 0.85, height * 0.80);
      camera.lookAt(new THREE.Vector3(0, height * 0.83, 0));
      camera.updateProjectionMatrix();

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
    } catch (e) {
      start2DFallback('model setup: ' + (e && e.message ? e.message : e));
    }
  }, function (p) {
    if (p && p.total && p.loaded >= p.total) bridge('progress', 'loaded');
  }, function (e) {
    start2DFallback('model load: ' + (e && e.message ? e.message : e));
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
      mouthMeshes[i].morphTargetInfluences[mouthMeshes[i].morphTargetDictionary.mouthOpen] = mouth;
    }
    for (i = 0; i < smileMeshes.length; i++) {
      smileMeshes[i].morphTargetInfluences[smileMeshes[i].morphTargetDictionary.mouthSmile] = state === 'speaking' ? 0.15 : 0.35;
    }
    try {
      renderer.render(scene, camera);
      frames++;
      if (frames === 3) bridge('frame', 'ok');
    } catch (e) {
      fail('render: ' + (e && e.message ? e.message : e));
    }
  }
  animate();

  window.MeherStage = window.MeherStage || {};
  window.MeherStage.set = function (s, l) {
    state = s || 'idle';
    level = typeof l === 'number' ? l : 0;
  };
})();
