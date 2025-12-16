package kr.java.security.service;

import kr.java.security.model.entity.UserAccount;
import kr.java.security.model.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserAccountRepository userAccountRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        // 1. 부모 클래스에서 기본 사용자 정보 로드
        OAuth2User oauth2User = super.loadUser(userRequest);

        // 2. OAuth2 제공자 확인 (github, google 등)
        String provider = userRequest.getClientRegistration().getRegistrationId();

        // 3. 제공자별 사용자 정보 추출
        String providerId;
        String name;
        String nameAttributeKey; // #2-1


        if ("github".equals(provider)) {
//            System.out.println(oauth2User.getAttributes());

            // GitHub id는 Integer 타입으로 반환됨
            // getAttribute()는 Object를 반환하므로 String.valueOf()로 안전하게 변환
            Object idAttribute = oauth2User.getAttribute("id");
            providerId = String.valueOf(idAttribute);  // Integer → String 변환

            name = oauth2User.getAttribute("login");  // GitHub 사용자명
            nameAttributeKey = "id"; // #2-2
            // #2-3
        } else if ("google".equals(provider)) {
            providerId = oauth2User.getAttribute("sub");
            name = oauth2User.getAttribute("name");
            nameAttributeKey = "sub";
        } else {
            throw new OAuth2AuthenticationException("지원하지 않는 로그인 제공자입니다: " + provider);
        }

        // 4. 기존 사용자 조회 또는 새 사용자 생성
        UserAccount user = userAccountRepository
                .findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> createOAuth2User(provider, providerId, name));

        // 5. Spring Security가 사용할 OAuth2User 반환
        // DefaultOAuth2User에 우리 시스템의 권한 정보를 담아 반환
        return new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority(user.getRole())),
                oauth2User.getAttributes(),
                // #2-4
                nameAttributeKey
        );
    }

    private UserAccount createOAuth2User(String provider, String providerId, String name) {
        // username은 provider_providerId 형태로 생성 (예: github_12345678)
        String username = provider + "_" + providerId;

        UserAccount newUser = new UserAccount(
                username,
                "ROLE_USER",
                provider,
                providerId
        );

        return userAccountRepository.save(newUser);
    }
}