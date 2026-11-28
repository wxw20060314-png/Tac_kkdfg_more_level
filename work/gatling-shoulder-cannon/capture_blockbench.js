// BlockbenchMCP execute_script function body. Renders native animation frames into window.__gatlingActualPackage.

return (async()=>{
 const spin=Animation.all.find(a=>a.name==='spin');
 Modes.options.animate.select();spin.select();
 Animation.all.forEach(a=>a.playing=a===spin);Cube.all.forEach(c=>c.visibility=true);
 const current=Preview.selected; const p=Screencam.NoAAPreview; p.isOrtho=true; p.camOrtho.copy(current.camOrtho); p.controls.object=p.camOrtho; p.controls.target.copy(current.controls.target); p.resize(1000,800); p.camOrtho.zoom=1.6; p.camOrtho.updateProjectionMatrix();
 const frames=[],angles=[];
 for(let i=0;i<16;i++){
  Timeline.setTime(i/16);Animator.preview();
  const rotor=Group.all.find(g=>g.name==='barrel_spin'),receiver=Group.all.find(g=>g.name==='receiver');
  angles.push({time:i/16,rotorZ:rotor.mesh.rotation.z,receiverZ:receiver.mesh.rotation.z});
  frames.push(await new Promise(resolve=>p.screenshot({crop:false},resolve)));
 }
 Timeline.setTime(0);Animation.all.forEach(a=>a.playing=false);Modes.options.edit.select();Canvas.updateAll();
 const preview=await new Promise(resolve=>p.screenshot({width:900,height:720,crop:true},resolve));
 const anims={format_version:'1.8.0',animations:{}};
 for(const a of Animation.all)anims.animations[a.name]=a.compileBedrockAnimation();
 window.__gatlingActualPackage={frames,angles,preview,project:Codecs.project.compile(),geometry:Codecs.bedrock.compile(),animations:anims,texture:window.__gatlingDelivery.atlas,glow:window.__gatlingDelivery.glow};return {frames:frames.length,renderSize:[p.canvas.width,p.canvas.height]};
})();
