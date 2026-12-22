import * as ort from './ort5.js';
let session, vectors;
async function getFile(name){
 const r=await fetch(name);if(!r.ok)throw Error(name+' '+r.status);return r.arrayBuffer()
}
async function start(){
 ort.env.wasm.wasmPaths={mjs:new URL("./runtime5.js",import.meta.url).href};ort.env.wasm.numThreads=1;ort.env.wasm.proxy=false;
 ort.env.wasm.wasmBinary=new Uint8Array(await getFile('ort-wasm-simd-threaded.wasm'));
 vectors=new Float32Array(await getFile('classes.bin'));
 session=await ort.InferenceSession.create(new Uint8Array(await getFile('eyes.onnx')),{executionProviders:['wasm']});
}
const center=[.48145466,.4578275,.40821073],sigma=[.26862954,.26130258,.27577711];
self.onmessage=async({data})=>{
 try{
 if(!session)await start();
 const photo=await createImageBitmap(data),n=224,canvas=new OffscreenCanvas(n,n),ctx=canvas.getContext('2d');
 ctx.imageSmoothingEnabled=true;ctx.imageSmoothingQuality='high';
 const size=Math.min(photo.width,photo.height);
 ctx.drawImage(photo,(photo.width-size)/2,(photo.height-size)/2,size,size,0,0,n,n);photo.close();
 const pixels=ctx.getImageData(0,0,n,n).data,plane=n*n,inputs=new Float32Array(plane*3);
 for(let channel=0;channel<3;channel++)for(let j=0;j<plane;j++)inputs[channel*plane+j]=(pixels[j*4+channel]/255-center[channel])/sigma[channel];
 const out=await session.run({pixel_values:new ort.Tensor('float32',inputs,[1,3,n,n])});
 const x=out.image_embeds.data,l=x.length,amp=Math.hypot(...x),rank=[];
 for(let k=0;k<vectors.length/l;k++){
  let score=0;for(let i=0;i<l;i++)score+=vectors[l*k+i]*x[i];rank.push([k,score/amp])
 }
 rank.sort((a,b)=>b[1]-a[1]);self.postMessage({choices:rank.slice(0,5)});
 }catch(e){self.postMessage({error:String(e)})}
}

