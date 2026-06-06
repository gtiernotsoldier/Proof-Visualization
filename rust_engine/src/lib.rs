use serde::{Deserialize, Serialize};
use serde_json;
use std::ffi::{CStr, CString};
use std::os::raw::c_char;

#[derive(Serialize, Deserialize, Debug)]
pub struct ProofNode {
    pub id: String,
    pub label: String,
    pub children: Vec<String>,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct ProofResult {
    pub valid: bool,
    pub message: String,
    pub nodes: Vec<ProofNode>,
}

/// Parse proof input and return JSON result
/// This is a demo implementation - in production this would contain real proof parsing logic
fn parse_proof_internal(input: &str) -> ProofResult {
    // Demo: Create a simple proof tree based on input
    let nodes = vec![
        ProofNode {
            id: "root".to_string(),
            label: format!("Conclusion: {}", input),
            children: vec!["step1".to_string(), "step2".to_string()],
        },
        ProofNode {
            id: "step1".to_string(),
            label: "Premise 1: a = b".to_string(),
            children: vec![],
        },
        ProofNode {
            id: "step2".to_string(),
            label: "Premise 2: a + c = b + c".to_string(),
            children: vec![],
        },
    ];

    ProofResult {
        valid: true,
        message: "Proof parsed successfully (demo)".to_string(),
        nodes,
    }
}

/// JNI-callable function that takes a string and returns a JSON string
#[no_mangle]
pub extern "system" fn Java_com_proofofvisualization_app_ProofEngine_parseProof(
    env: jni::JNIEnv,
    _class: jni::objects::JClass,
    input: jni::objects::JString,
) -> jni::objects::JString {
    // Get the input string from Java
    let input_str = env.get_string(&input).expect("Couldn't get java string");
    let input_rust = input_str.to_string_lossy().into_owned();

    // Parse the proof
    let result = parse_proof_internal(&input_rust);

    // Serialize to JSON
    let json_str = serde_json::to_string(&result).unwrap_or_else(|e| {
        format!(r#"{{"valid":false,"message":"Serialization error: {}","nodes":[]}}"#, e)
    });

    // Convert back to Java string
    let output = CString::new(json_str).expect("Couldn't create CString");
    env.new_string(output.to_str().unwrap())
        .expect("Couldn't create java string")
}

/// FFI function for non-JNI callers (optional)
#[no_mangle]
pub extern "C" fn parse_proof(input: *const c_char) -> *mut c_char {
    let input_str = unsafe {
        CStr::from_ptr(input)
            .to_str()
            .unwrap_or("empty input")
    };

    let result = parse_proof_internal(input_str);
    let json_str = serde_json::to_string(&result).unwrap_or_default();

    CString::new(json_str)
        .expect("Couldn't create CString")
        .into_raw()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn test_parse_proof() {
        let result = parse_proof_internal("a=b");
        assert!(result.valid);
        assert_eq!(result.nodes.len(), 3);
    }
}
